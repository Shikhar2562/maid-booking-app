package com.maidbooking;

import com.maidbooking.booking.*;
import com.maidbooking.domain.*;
import com.maidbooking.payment.*;
import com.maidbooking.repository.*;
import com.maidbooking.service.*;
import org.junit.jupiter.api.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class BookingTest {
    private final Instant now = Instant.parse("2030-01-01T00:00:00Z");
    private final MaidRepository maids = new InMemoryMaidRepository();
    private final BookingRepository bookings = new InMemoryBookingRepository();
    private final Inventory inventory = new Inventory(bookings);
    private final MaidService discovery = new MaidService(maids, inventory, MaidService.defaultFilters());
    private final BookingService service = new BookingService(maids, bookings, inventory,
        List.of(new InstantBooking(), new ScheduledBooking(), new RecurringBooking()),
        List.of(new MockPaymentMethod("UPI")), new StandardRefundPolicy(), Clock.fixed(now, ZoneOffset.UTC));
    private final UUID maidId = UUID.randomUUID();
    @BeforeEach void setup() {
        discovery.add(new Maid(maidId,"Asha","Indiranagar",Set.of("cleaning"),"female",4.5,
            new BigDecimal("200"),List.of(new Slot(now,now.plus(Duration.ofDays(90))))));
    }
    private BookingRequest request(Instant start) {
        return new BookingRequest(maidId,"customer","cleaning","SCHEDULED",start,60,null,null);
    }
    @Test void overlapAndCancellation() {
        Instant start = now.plusSeconds(3600);
        Booking b = service.book(request(start));
        assertThrows(IllegalStateException.class, () -> service.book(request(start.plusSeconds(1800))));
        SearchCriteria c = new SearchCriteria("Indiranagar","cleaning",4.0,null,null,null,new Slot(start,start.plusSeconds(3600)));
        assertTrue(discovery.search(c).isEmpty());
        service.cancel(b.id(),b.occurrences().get(0).id());
        assertEquals(1,discovery.search(c).size());
        assertDoesNotThrow(() -> service.book(request(start)));
    }
    @Test void paymentAndRefund() {
        Booking b = service.book(request(now.plusSeconds(3600)));
        UUID id = b.occurrences().get(0).id();
        Booking paid = service.pay(b.id(),id,"UPI");
        assertEquals(paid,service.pay(b.id(),id,"UPI"));
        Booking cancelled = service.cancel(b.id(),id);
        assertEquals(new BigDecimal("100.00"),cancelled.occurrence(id).refund());
        assertThrows(IllegalStateException.class, () -> service.pay(b.id(),id,"UPI"));
    }
    @Test void recurringCancellation() {
        Booking b = service.book(new BookingRequest(maidId,"customer","cleaning","RECURRING",now.plusSeconds(3600),60,2,Set.of(DayOfWeek.SUNDAY)));
        assertEquals(2,b.occurrences().size());
        Booking updated = service.cancel(b.id(),b.occurrences().get(0).id());
        assertEquals(Occurrence.Status.RESERVED,updated.occurrences().get(1).status());
        assertTrue(service.cancel(b.id(),null).occurrences().stream().allMatch(o -> o.status()==Occurrence.Status.CANCELLED));
    }
    @Test void simultaneousBookings() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch gate = new CountDownLatch(1);
        Callable<Boolean> task = () -> { gate.await(); try { service.book(request(now.plusSeconds(3600))); return true; } catch (IllegalStateException e) { return false; } };
        try {
            Future<Boolean> a = pool.submit(task), b = pool.submit(task);
            gate.countDown();
            assertNotEquals(a.get(5,TimeUnit.SECONDS),b.get(5,TimeUnit.SECONDS));
        } finally { pool.shutdownNow(); }
    }
    @Test void recurringReservationIsAtomic() {
        Instant start = now.plusSeconds(3600);
        service.book(request(start.plus(Duration.ofDays(7))));
        DayOfWeek day = start.atZone(ZoneOffset.UTC).getDayOfWeek();
        assertThrows(IllegalStateException.class, () -> service.book(new BookingRequest(maidId,"customer","cleaning","RECURRING",start,60,2,Set.of(day))));
        assertDoesNotThrow(() -> service.book(request(start)));
    }
}

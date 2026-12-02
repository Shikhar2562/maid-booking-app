package com.maidbooking.service;

import com.maidbooking.booking.*;
import com.maidbooking.domain.*;
import com.maidbooking.payment.*;
import com.maidbooking.repository.*;
import java.math.*;
import java.time.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
public class BookingService {
    private final MaidRepository maids;
    private final BookingRepository bookings;
    private final Inventory inventory;
    private final Map<String, BookingStrategy> strategies;
    private final Map<String, PaymentMethod> methods;
    private final RefundPolicy refunds;
    private final Clock clock;
    public BookingService(MaidRepository maids, BookingRepository bookings, Inventory inventory,
                          List<BookingStrategy> strategies, List<PaymentMethod> methods, RefundPolicy refunds, Clock clock) {
        this.maids = maids; this.bookings = bookings; this.inventory = inventory; this.refunds = refunds; this.clock = clock;
        this.strategies = strategies.stream().collect(Collectors.toUnmodifiableMap(BookingStrategy::type, Function.identity()));
        this.methods = methods.stream().collect(Collectors.toUnmodifiableMap(PaymentMethod::type, Function.identity()));
    }
    public Booking get(UUID id) { return bookings.find(id).orElseThrow(() -> new NoSuchElementException("Booking not found")); }
    public Booking book(BookingRequest r) {
        Maid maid = maids.find(r.maidId()).orElseThrow(() -> new NoSuchElementException("Maid not found"));
        BookingStrategy strategy = strategies.get(r.type().toUpperCase(Locale.ROOT));
        if (strategy == null || !maid.offers(r.service())) throw new IllegalArgumentException("Unsupported booking type or service");
        return inventory.locked(maid.id(), () -> {
            List<Slot> slots = strategy.slots(r, clock.instant()).stream().sorted(Comparator.comparing(Slot::start)).toList();
            if (slots.isEmpty()) throw new IllegalArgumentException("No occurrences");
            for (int i = 0; i < slots.size(); i++) {
                if (i > 0 && slots.get(i-1).overlaps(slots.get(i))) throw new IllegalArgumentException("Overlapping occurrences");
                if (!inventory.available(maid, slots.get(i))) throw new IllegalStateException("Maid unavailable");
            }
            BigDecimal price = maid.hourlyPrice().multiply(BigDecimal.valueOf(r.durationMinutes())).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
            return bookings.save(new Booking(UUID.randomUUID(), maid.id(), r.customerId(), r.service(), strategy.type(),
                slots.stream().map(s -> Occurrence.reserve(s, price)).toList()));
        });
    }
    public Booking pay(UUID bookingId, UUID occurrenceId, String method) {
        if (method == null) throw new IllegalArgumentException("Payment method required");
        PaymentMethod gateway = methods.get(method.toUpperCase(Locale.ROOT));
        if (gateway == null) throw new IllegalArgumentException("Unsupported payment method");
        return inventory.locked(get(bookingId).maidId(), () -> {
            Booking b = get(bookingId); Occurrence o = b.occurrence(occurrenceId);
            if (o.status() == Occurrence.Status.PAID) {
                if (!gateway.type().equals(o.paymentMethod())) throw new IllegalStateException("Already paid with another method");
                return b;
            }
            if (o.status() != Occurrence.Status.RESERVED || !clock.instant().isBefore(o.slot().end())) throw new IllegalStateException("Cannot pay occurrence");
            return bookings.save(b.replace(o.pay(gateway.type(), gateway.charge(o.id(), o.amount()))));
        });
    }
    public Booking cancel(UUID bookingId, UUID occurrenceId) {
        return inventory.locked(get(bookingId).maidId(), () -> {
            Booking b = get(bookingId);
            List<Occurrence> selected = occurrenceId == null ? b.occurrences() : List.of(b.occurrence(occurrenceId));
            Instant now = clock.instant();
            for (Occurrence o : selected) {
                if (o.status() == Occurrence.Status.CANCELLED) continue;
                if (!now.isBefore(o.slot().end())) {
                    if (occurrenceId != null) throw new IllegalStateException("Occurrence already ended");
                    continue;
                }
                BigDecimal refund = refunds.refund(o, now);
                if (refund.signum() > 0) methods.get(o.paymentMethod()).refund(o.paymentReference(), refund);
                b = bookings.save(b.replace(o.cancel(refund)));
            }
            return b;
        });
    }
}

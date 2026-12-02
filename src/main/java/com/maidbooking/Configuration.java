package com.maidbooking;

import com.maidbooking.booking.*;
import com.maidbooking.payment.*;
import com.maidbooking.repository.*;
import com.maidbooking.service.*;
import org.springframework.context.annotation.Bean;
import java.time.Clock;
import java.util.List;
@org.springframework.context.annotation.Configuration
public class Configuration {
    @Bean MaidRepository maids() { return new InMemoryMaidRepository(); }
    @Bean BookingRepository bookings() { return new InMemoryBookingRepository(); }
    @Bean Inventory inventory(BookingRepository b) { return new Inventory(b); }
    @Bean Clock clock() { return Clock.systemUTC(); }
    @Bean MaidService maidService(MaidRepository m, Inventory i) { return new MaidService(m,i,MaidService.defaultFilters()); }
    @Bean BookingStrategy instantBooking() { return new InstantBooking(); }
    @Bean BookingStrategy scheduledBooking() { return new ScheduledBooking(); }
    @Bean BookingStrategy recurringBooking() { return new RecurringBooking(); }
    @Bean PaymentMethod card() { return new MockPaymentMethod("CARD"); }
    @Bean PaymentMethod upi() { return new MockPaymentMethod("UPI"); }
    @Bean PaymentMethod wallet() { return new MockPaymentMethod("WALLET"); }
    @Bean RefundPolicy refundPolicy() { return new StandardRefundPolicy(); }
    @Bean BookingService bookingService(MaidRepository m, BookingRepository b, Inventory i, List<BookingStrategy> s,
                                        List<PaymentMethod> p, RefundPolicy r, Clock c) { return new BookingService(m,b,i,s,p,r,c); }
}

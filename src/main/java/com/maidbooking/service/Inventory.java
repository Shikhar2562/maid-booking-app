package com.maidbooking.service;

import com.maidbooking.domain.*;
import com.maidbooking.repository.BookingRepository;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.function.Supplier;
public class Inventory {
    private final BookingRepository bookings;
    private final ConcurrentMap<UUID, Object> locks = new ConcurrentHashMap<>();
    public Inventory(BookingRepository bookings) { this.bookings = bookings; }
    public <T> T locked(UUID maidId, Supplier<T> action) {
        synchronized (locks.computeIfAbsent(maidId, id -> new Object())) { return action.get(); }
    }
    public boolean available(Maid maid, Slot slot) {
        return maid.covers(slot) && bookings.byMaid(maid.id()).stream().flatMap(b -> b.occurrences().stream())
            .noneMatch(o -> o.status() != Occurrence.Status.CANCELLED && o.slot().overlaps(slot));
    }
}

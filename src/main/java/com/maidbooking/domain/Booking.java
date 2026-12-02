package com.maidbooking.domain;

import java.util.*;
public record Booking(UUID id, UUID maidId, String customerId, String service, String type, List<Occurrence> occurrences) {
    public Booking { occurrences = List.copyOf(occurrences); }
    public Booking replace(Occurrence updated) {
        return new Booking(id, maidId, customerId, service, type,
            occurrences.stream().map(o -> o.id().equals(updated.id()) ? updated : o).toList());
    }
    public Occurrence occurrence(UUID id) {
        return occurrences.stream().filter(o -> o.id().equals(id)).findFirst().orElseThrow(() -> new NoSuchElementException("Occurrence not found"));
    }
}

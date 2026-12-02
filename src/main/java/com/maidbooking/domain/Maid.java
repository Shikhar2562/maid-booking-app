package com.maidbooking.domain;

import java.util.*;
import java.math.BigDecimal;
public record Maid(UUID id, String name, String locality, Set<String> skills, String gender,
                   double rating, BigDecimal hourlyPrice, List<Slot> availability) {
    public Maid {
        if (id == null || name == null || name.isBlank() || locality == null || locality.isBlank()
            || skills == null || skills.isEmpty() || skills.stream().anyMatch(s -> s == null || s.isBlank())
            || gender == null || gender.isBlank() || !Double.isFinite(rating) || rating < 0 || rating > 5
            || hourlyPrice == null || hourlyPrice.signum() <= 0 || availability == null || availability.isEmpty())
            throw new IllegalArgumentException("Invalid maid profile");
        skills = Set.copyOf(skills); availability = List.copyOf(availability);
    }
    public boolean offers(String skill) { return skills.stream().anyMatch(s -> s.equalsIgnoreCase(skill)); }
    public boolean covers(Slot slot) { return availability.stream().anyMatch(s -> s.contains(slot)); }
}

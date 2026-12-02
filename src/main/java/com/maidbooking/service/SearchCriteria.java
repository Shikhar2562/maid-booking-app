package com.maidbooking.service;

import com.maidbooking.domain.Slot;
import java.math.BigDecimal;
import java.util.Set;
public record SearchCriteria(String locality, String service, Double minRating, BigDecimal maxPrice,
                             String gender, Set<String> skills, Slot slot) {}

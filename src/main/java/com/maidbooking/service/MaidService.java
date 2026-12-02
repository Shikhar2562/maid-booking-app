package com.maidbooking.service;

import com.maidbooking.domain.*;
import com.maidbooking.repository.*;
import java.util.*;
public class MaidService {
    private final MaidRepository maids;
    private final Inventory inventory;
    private final List<MaidFilter> filters;
    public MaidService(MaidRepository maids, Inventory inventory, List<MaidFilter> filters) {
        this.maids = maids; this.inventory = inventory; this.filters = List.copyOf(filters);
    }
    public Maid add(Maid maid) { return maids.save(maid); }
    public List<Maid> search(SearchCriteria c) {
        if (c.slot() == null) throw new IllegalArgumentException("Search slot required");
        if (c.minRating() != null && (!Double.isFinite(c.minRating()) || c.minRating() < 0 || c.minRating() > 5)
            || c.maxPrice() != null && c.maxPrice().signum() < 0) throw new IllegalArgumentException("Invalid filter");
        return maids.all().stream().filter(m -> filters.stream().allMatch(f -> f.matches(m,c)))
            .filter(m -> inventory.locked(m.id(), () -> inventory.available(m,c.slot()))).toList();
    }
    public static List<MaidFilter> defaultFilters() {
        return List.of((m,c) -> c.locality() == null || m.locality().equalsIgnoreCase(c.locality()),
            (m,c) -> c.service() == null || m.offers(c.service()),
            (m,c) -> c.minRating() == null || m.rating() >= c.minRating(),
            (m,c) -> c.maxPrice() == null || m.hourlyPrice().compareTo(c.maxPrice()) <= 0,
            (m,c) -> c.gender() == null || m.gender().equalsIgnoreCase(c.gender()),
            (m,c) -> c.skills() == null || c.skills().stream().allMatch(m::offers));
    }
}

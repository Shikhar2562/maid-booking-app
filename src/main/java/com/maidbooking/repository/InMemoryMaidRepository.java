package com.maidbooking.repository;

import com.maidbooking.domain.Maid;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class InMemoryMaidRepository implements MaidRepository {
    private final Map<UUID, Maid> data = new ConcurrentHashMap<>();
    public Maid save(Maid value) { data.put(value.id(), value); return value; }
    public Optional<Maid> find(UUID id) { return Optional.ofNullable(data.get(id)); }
    public List<Maid> all() { return List.copyOf(data.values()); }
}

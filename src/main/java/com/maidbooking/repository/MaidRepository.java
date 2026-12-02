package com.maidbooking.repository;

import com.maidbooking.domain.Maid;
import java.util.*;
public interface MaidRepository {
    Maid save(Maid maid);
    Optional<Maid> find(UUID id);
    List<Maid> all();
}

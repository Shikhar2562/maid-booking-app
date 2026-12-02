package com.maidbooking.service;

import com.maidbooking.domain.Maid;
@FunctionalInterface
public interface MaidFilter { boolean matches(Maid maid, SearchCriteria criteria); }

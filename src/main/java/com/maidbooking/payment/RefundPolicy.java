package com.maidbooking.payment;

import com.maidbooking.domain.Occurrence;
import java.math.BigDecimal;
import java.time.Instant;
public interface RefundPolicy { BigDecimal refund(Occurrence occurrence, Instant now); }

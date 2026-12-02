package com.maidbooking.payment;

import com.maidbooking.domain.Occurrence;
import java.math.*;
import java.time.*;
public class StandardRefundPolicy implements RefundPolicy {
    public BigDecimal refund(Occurrence o, Instant now) {
        if (o.status() != Occurrence.Status.PAID) return BigDecimal.ZERO;
        return o.slot().start().isBefore(now.plus(Duration.ofHours(24)))
            ? o.amount().multiply(new BigDecimal("0.5")).setScale(2, RoundingMode.HALF_UP) : o.amount();
    }
}

package com.maidbooking.domain;

import java.util.UUID;
import java.math.BigDecimal;
public record Occurrence(UUID id, Slot slot, BigDecimal amount, Status status, String paymentMethod,
                         String paymentReference, BigDecimal refund) {
    public enum Status { RESERVED, PAID, CANCELLED }
    public static Occurrence reserve(Slot slot, BigDecimal amount) {
        return new Occurrence(UUID.randomUUID(), slot, amount, Status.RESERVED, null, null, BigDecimal.ZERO);
    }
    public Occurrence pay(String method, String reference) {
        if (status != Status.RESERVED) throw new IllegalStateException("Occurrence is not reserved");
        return new Occurrence(id, slot, amount, Status.PAID, method, reference, BigDecimal.ZERO);
    }
    public Occurrence cancel(BigDecimal refund) {
        if (status == Status.CANCELLED) return this;
        return new Occurrence(id, slot, amount, Status.CANCELLED, paymentMethod, paymentReference, refund);
    }
}

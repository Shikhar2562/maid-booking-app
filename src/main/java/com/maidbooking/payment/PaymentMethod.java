package com.maidbooking.payment;

import java.math.BigDecimal;
import java.util.UUID;
public interface PaymentMethod {
    String type();
    String charge(UUID occurrenceId, BigDecimal amount);
    void refund(String reference, BigDecimal amount);
}

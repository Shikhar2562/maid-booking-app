package com.maidbooking.payment;

import java.math.BigDecimal;
import java.util.*;
public class MockPaymentMethod implements PaymentMethod {
    private final String type;
    public MockPaymentMethod(String type) { this.type = type; }
    public String type() { return type; }
    public String charge(UUID occurrenceId, BigDecimal amount) { return type + "-" + occurrenceId; }
    public void refund(String reference, BigDecimal amount) { }
}

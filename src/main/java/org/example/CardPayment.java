package org.example;

import java.math.BigDecimal;

public record CardPayment(BigDecimal amount, String lastFourDigits) implements Payment {
}

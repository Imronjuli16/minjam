package com.minjam.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record LoanRequest(
        @NotNull @Positive BigDecimal amount,
        @NotNull @Min(1) Integer tenorMonths,
        @NotBlank String purpose) {
}

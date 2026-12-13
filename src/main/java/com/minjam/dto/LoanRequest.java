package com.minjam.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record LoanRequest(
                @NotBlank @Email String email,
                @NotNull @Positive BigDecimal amount,
                @NotNull @Min(1) Integer tenorMonths) {
}

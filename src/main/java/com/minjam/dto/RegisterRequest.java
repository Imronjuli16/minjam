package com.minjam.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record RegisterRequest(
        @NotBlank String fullName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, message = "minimal 6 karakter") String password,
        String phoneNumber,
        @NotNull @Positive BigDecimal monthlyIncome) {
}

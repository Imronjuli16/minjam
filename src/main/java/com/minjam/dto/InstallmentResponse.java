package com.minjam.dto;

import com.minjam.entity.InstallmentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InstallmentResponse(
        Long id,
        Integer installmentNumber,
        LocalDate dueDate,
        BigDecimal amount,
        InstallmentStatus status,
        LocalDateTime paidAt) {
}

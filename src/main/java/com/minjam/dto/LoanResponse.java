package com.minjam.dto;

import com.minjam.entity.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record LoanResponse(
                Long id,
                String borrowerName,
                BigDecimal amount,
                Integer tenorMonths,
                BigDecimal monthlyInterestRate,
                BigDecimal totalRepayment,
                BigDecimal monthlyInstallment,
                LoanStatus status,
                LocalDateTime createdAt,
                LocalDateTime approvedAt,
                List<InstallmentResponse> installments) {
}

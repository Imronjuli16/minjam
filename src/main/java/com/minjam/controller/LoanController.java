package com.minjam.controller;

import com.minjam.dto.LoanRequest;
import com.minjam.dto.LoanResponse;
import com.minjam.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/** Endpoint untuk nasabah (harus login). */
@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse apply(Authentication auth, @Valid @RequestBody LoanRequest request) {
        return loanService.apply(auth.getName(), request);
    }

    @GetMapping
    public List<LoanResponse> myLoans(Authentication auth) {
        return loanService.myLoans(auth.getName());
    }

    @GetMapping("/{id}")
    public LoanResponse detail(@PathVariable Long id, Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return loanService.getById(id, auth.getName(), admin);
    }

    @PostMapping("/{id}/payments")
    public LoanResponse pay(@PathVariable Long id, Authentication auth, BigDecimal Amount) {
        return loanService.payNextInstallment(id, auth.getName(), Amount);
    }
}

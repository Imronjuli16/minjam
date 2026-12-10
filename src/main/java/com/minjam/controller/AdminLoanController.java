package com.minjam.controller;

import com.minjam.dto.LoanResponse;
import com.minjam.entity.LoanStatus;
import com.minjam.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

/** Endpoint khusus ADMIN (diatur di SecurityConfig: /api/admin/**). */
@RestController
@RequestMapping("/api/admin/loans")
@RequiredArgsConstructor
public class AdminLoanController {

    private final LoanService loanService;

    @GetMapping
    public List<LoanResponse> all(@RequestParam(required = false) LoanStatus status) {
        return loanService.listAll(status);
    }

    @PostMapping("/{id}/approve")
    public LoanResponse approve(@PathVariable Long id) {
        return loanService.approve(id);
    }

    @PostMapping("/{id}/reject")
    public LoanResponse reject(@PathVariable Long id) {
        return loanService.reject(id);
    }

    @GetMapping("/{id}")
    public LoanResponse detail(@PathVariable Long id, Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return loanService.getById(id, auth.getName(), admin);
    }

    @PostMapping("/{id}/disburse")
    public LoanResponse disburse(@PathVariable Long id) {
        return loanService.disburse(id);
    }
}

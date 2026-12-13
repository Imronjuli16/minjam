package com.minjam.service;

import com.minjam.dto.InstallmentResponse;
import com.minjam.dto.LoanRequest;
import com.minjam.dto.LoanResponse;
import com.minjam.entity.*;
import com.minjam.exception.BadRequestException;
import com.minjam.exception.ResourceNotFoundException;
import com.minjam.repository.UserRepository;
import com.minjam.repository.InstallmentRepository;
import com.minjam.repository.LoanRepository;
import com.minjam.repository.PaymentRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final InstallmentRepository installmentRepository;
    private final PaymentRepository paymentRepository;
    private final BigDecimal interestRate = new BigDecimal("0.05"); // 5% interest rate
    private final BigDecimal penaltyRate = new BigDecimal("0.02"); // 2% penalty rate
    private final BigDecimal monthlyRate;
    private final BigDecimal minAmount;
    private final BigDecimal maxAmount;
    private final int maxTenor;

    public LoanService(LoanRepository loanRepository,
            UserRepository userRepository,
            InstallmentRepository installmentRepository,
            PaymentRepository paymentRepository,
            @Value("${minjam.loan.monthly-interest-rate}") BigDecimal monthlyRate,
            @Value("${minjam.loan.min-amount}") BigDecimal minAmount,
            @Value("${minjam.loan.max-amount}") BigDecimal maxAmount,
            @Value("${minjam.loan.max-tenor-months}") int maxTenor) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.installmentRepository = installmentRepository;
        this.paymentRepository = paymentRepository;
        this.monthlyRate = monthlyRate;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.maxTenor = maxTenor;
    }

    // Nasabah Mengajukan pinjaman
    @Transactional
    public LoanResponse apply(String email, LoanRequest request) {
        // Implementasi logika pengajuan pinjaman
        Users user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validasi jumlah pinjaman, tenor, dsb.
        if (request.amount().compareTo(minAmount) < 0 || request.amount().compareTo(maxAmount) > 0) {
            throw new IllegalArgumentException("Loan amount must be between " + minAmount + " and " + maxAmount);
        }

        if (request.tenorMonths() < 1) {
            throw new IllegalArgumentException("Loan tenor must be at least 1 month");
        }

        if (request.tenorMonths() > maxTenor) {
            throw new IllegalArgumentException("Loan tenor Max " + maxTenor + " months");
        }

        if (loanRepository.existsByUsersIdAndStatusIn(user.getId(), List.of(LoanStatus.PENDING, LoanStatus.ACTIVE))) {
            throw new IllegalStateException("You already have a pending loan application");
        }

        // Bunga flat: total = pokok + pokok * bunga/bulan * tenor
        BigDecimal interest = request.amount().multiply(monthlyRate)
                .multiply(BigDecimal.valueOf(request.tenorMonths()));
        BigDecimal total = request.amount().add(interest).setScale(2, RoundingMode.HALF_UP);
        BigDecimal monthly = total.divide(BigDecimal.valueOf(request.tenorMonths()), 2, RoundingMode.HALF_UP);

        // Aturan sederhana: cicilan tidak boleh lebih dari 50% penghasilan bulanan
        BigDecimal income = user.getMonthlyIncome() == null ? BigDecimal.ZERO : user.getMonthlyIncome();
        if (monthly.compareTo(income.multiply(new BigDecimal("0.5"))) > 0) {
            throw new BadRequestException("Cicilan per bulan (" + monthly + ") melebihi 50% penghasilan Anda");
        }

        // Simpan ke database dan kembalikan response
        Loan loan = new Loan();
        loan.setUsers(user);
        loan.setPrincipal(request.amount());
        loan.setTenorMonths(request.tenorMonths());
        loan.setInterestRate(monthlyRate);
        loan.setMonthlyInstallment(monthly);
        loan.setTotalRepayment(total);
        loan.setStatus(LoanStatus.PENDING);
        loan.setCreatedBy(request.email());
        loan.setCreatedAt(LocalDateTime.now());
        loan.setUpdatedBy(request.email());
        loan.setUpdatedAt(LocalDateTime.now());
        loanRepository.save(loan);
        return toResponse(loan);

    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getLoans(String email) {
        return loanRepository.findByUsersEmailOrderByCreatedAtDesc(email).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> myLoans(String email) {
        return loanRepository.findByUsersEmailOrderByCreatedAtDesc(email).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LoanResponse getLoan(String email, Long loanId) {
        Loan loan = loanRepository.findByIdAndUsersEmail(loanId, email);
        if (loan == null) {
            throw new RuntimeException("Loan not found");
        }
        return toResponse(loan);
    }

    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));
        return toResponse(loan);
    }

    @Transactional(readOnly = true)
    public LoanResponse getById(Long id, String email, boolean admin) {
        Loan loan = findLoan(id);
        checkOwner(loan, email, admin);
        return toResponse(loan);
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> listAll(LoanStatus status) {
        List<Loan> loans = status == null
                ? loanRepository.findAllByOrderByCreatedAtDesc()
                : loanRepository.findByStatusOrderByCreatedAtDesc(status);
        return loans.stream().map(this::toResponse).toList();
    }

    /** Admin menyetujui pinjaman -> status APPROVED */
    @Transactional
    public LoanResponse approve(Long id) {
        Loan loan = findLoan(id);
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BadRequestException("Hanya pinjaman berstatus PENDING yang bisa disetujui");
        }
        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovedAt(LocalDateTime.now());

        return toResponse(loanRepository.saveAndFlush(loan));
    }

    /** Admin menyetujui pinjaman -> status DISBURSED dan jadwal cicilan dibuat. */
    @Transactional
    public LoanResponse disburse(Long id) {
        Loan loan = findLoan(id);
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new BadRequestException("Hanya pinjaman berstatus APPROVED yang bisa disetujui");
        }
        loan.setStatus(LoanStatus.ACTIVE);
        loan.setApprovedAt(LocalDateTime.now());

        int n = loan.getTenorMonths();
        BigDecimal monthly = loan.getMonthlyInstallment();
        for (int i = 1; i <= n; i++) {
            Installment inst = new Installment();
            inst.setLoan(loan);
            inst.setSequenceNumber(i);
            inst.setDueDate(LocalDate.now().plusMonths(i));
            // cicilan terakhir menyesuaikan sisa pembulatan
            inst.setAmount(i == n
                    ? loan.getTotalRepayment().subtract(monthly.multiply(BigDecimal.valueOf(n - 1L)))
                    : monthly);
            inst.setStatus(InstallmentStatus.UNPAID);
            inst.setPaidAmount(BigDecimal.ZERO);
            inst.setPenalty(BigDecimal.ZERO);
            loan.getInstallments().add(inst);
        }
        return toResponse(loanRepository.saveAndFlush(loan));
    }

    @Transactional
    public LoanResponse reject(Long id) {
        Loan loan = findLoan(id);
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BadRequestException("Hanya pinjaman berstatus PENDING yang bisa ditolak");
        }
        loan.setStatus(LoanStatus.REJECTED);
        return toResponse(loanRepository.saveAndFlush(loan));
    }

    /** Nasabah membayar cicilan berikutnya yang belum lunas. */
    @Transactional
    public LoanResponse payNextInstallment(Long loanId, String email, BigDecimal amount) {
        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Loan loan = findLoan(loanId);
        checkOwner(loan, email, false);
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new BadRequestException("Loan Not aktif");
        }
        Installment next = loan.getInstallments().stream()
                .filter(i -> i.getStatus() == InstallmentStatus.UNPAID)
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Semua cicilan sudah lunas"));
        next.setStatus(InstallmentStatus.PAID);
        next.setPaidAmount(amount);
        next.setPaidAt(LocalDateTime.now());

        installmentRepository.save(next);

        Payment payment = new Payment();
        payment.setUsers(user);
        payment.setLoan(loan);
        payment.setInstallment(next);
        payment.setAmount(next.getPaidAmount());
        payment.setStatus(PaymentStatus.PAID);
        payment.setCreatedAt(LocalDateTime.now());
        payment.setCreatedBy(email);
        paymentRepository.save(payment);

        boolean allPaid = loan.getInstallments().stream()
                .allMatch(i -> i.getStatus() == InstallmentStatus.PAID);
        if (allPaid) {
            loan.setStatus(LoanStatus.PAID);
        }

        return toResponse(loanRepository.saveAndFlush(loan));
    }

    // ---------- helper ----------
    private Loan findLoan(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pinjaman tidak ditemukan"));
    }

    private void checkOwner(Loan loan, String email, boolean admin) {
        if (!admin && !loan.getUsers().getEmail().equals(email)) {
            throw new AccessDeniedException("Ini bukan pinjaman Anda");
        }
    }

    private LoanResponse toResponse(Loan l) {
        List<InstallmentResponse> inst = l.getInstallments().stream()
                .map(i -> new InstallmentResponse(i.getId(), i.getSequenceNumber(), i.getDueDate(),
                        i.getAmount(), i.getStatus(), i.getPaidAt()))
                .toList();
        return new LoanResponse(l.getId(), l.getUsers().getFullName(), l.getPrincipal(), l.getTenorMonths(),
                l.getInterestRate(), l.getTotalRepayment(), l.getMonthlyInstallment(),
                l.getStatus(), l.getCreatedAt(), l.getApprovedAt(), inst);
    }
}

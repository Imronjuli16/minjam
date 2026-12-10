package com.minjam.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minjam.entity.Loan;
import com.minjam.entity.LoanStatus;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByUsersId(Long userId);

    List<Loan> findByUsersIdAndStatus(Long userId, LoanStatus status);

    List<Loan> findByUsersEmailOrderByCreatedAtDesc(String email);

    List<Loan> findByStatusOrderByCreatedAtDesc(LoanStatus status);

    List<Loan> findAllByStatusOrderByCreatedAtDesc(LoanStatus status);

    List<Loan> findAllByOrderByCreatedAtDesc();

    List<Loan> findByStatus(LoanStatus status);

    Loan findByIdAndUsersEmail(Long id, String email) throws RuntimeException;

    boolean existsByUsersIdAndStatusIn(Long userId, Collection<LoanStatus> statuses);

}

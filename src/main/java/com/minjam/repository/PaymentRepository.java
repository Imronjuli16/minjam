package com.minjam.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minjam.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

}

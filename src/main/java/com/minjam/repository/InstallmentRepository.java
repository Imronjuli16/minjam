package com.minjam.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minjam.entity.Installment;

public interface InstallmentRepository extends JpaRepository<Installment, Long> {

}

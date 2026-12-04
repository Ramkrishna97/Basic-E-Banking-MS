package com.example.basic_e_banking_ms.repository;

import com.example.basic_e_banking_ms.entity.CibilScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CibilScoreRepository extends JpaRepository<CibilScore, Long> {
    Optional<CibilScore> findByCustomerId(Long customerId);
}
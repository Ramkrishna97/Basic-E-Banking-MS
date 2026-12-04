package com.example.basic_e_banking_ms.repository;

import com.example.basic_e_banking_ms.entity.Transaction;
import com.example.basic_e_banking_ms.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {
    List<Transaction> findByAccountId(Long accountId);
    List<Transaction> findByCustomerId(Long customerId);
    List<Transaction> findByAccountIdAndStatus(Long accountId, TransactionStatus status);
}
package com.example.basic_e_banking_ms.repository;

import com.example.basic_e_banking_ms.entity.Loan;
import com.example.basic_e_banking_ms.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long>, JpaSpecificationExecutor<Loan> {
    List<Loan> findByCustomerId(Long customerId);
    List<Loan> findByAccountId(Long accountId);
    List<Loan> findByCustomerIdAndStatus(Long customerId, LoanStatus status);
}
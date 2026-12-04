package com.example.basic_e_banking_ms.repository;

import com.example.basic_e_banking_ms.entity.Investment;
import com.example.basic_e_banking_ms.entity.InvestmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvestmentRepository extends JpaRepository<Investment, Long>, JpaSpecificationExecutor<Investment> {
    List<Investment> findByCustomerId(Long customerId);
    List<Investment> findByAccountId(Long accountId);
    List<Investment> findByCustomerIdAndInvestmentType(Long customerId, InvestmentType investmentType);
}
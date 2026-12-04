package com.example.basic_e_banking_ms.repository;

import com.example.basic_e_banking_ms.entity.Account;
import com.example.basic_e_banking_ms.entity.AccountType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long>, JpaSpecificationExecutor<Account> {
    Optional<Account> findByAccountNumber(String accountNumber);
    List<Account> findByCustomerId(Long customerId);
    Optional<Account> findByCustomerIdAndAccountType(Long customerId, AccountType accountType);
    boolean existsByAccountNumber(String accountNumber);
}
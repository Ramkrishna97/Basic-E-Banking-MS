package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.Account;
import com.example.basic_e_banking_ms.entity.AccountStatus;
import com.example.basic_e_banking_ms.entity.AccountType;
import com.example.basic_e_banking_ms.repository.AccountRepository;
import com.example.basic_e_banking_ms.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AccountService {

    private static final BigDecimal SAVINGS_MIN_BALANCE = BigDecimal.ZERO;
    private static final BigDecimal CURRENT_MIN_BALANCE = new BigDecimal("5000.00");

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final BusinessValidationService businessValidationService;
    private final InvestmentValidationService investmentValidationService;

    @Autowired
    public AccountService(AccountRepository accountRepository,
                          CustomerRepository customerRepository,
                          BusinessValidationService businessValidationService,
                          InvestmentValidationService investmentValidationService) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.businessValidationService = businessValidationService;
        this.investmentValidationService = investmentValidationService;
    }

    public Account createAccount(Long customerId, AccountType accountType, BigDecimal initialDeposit) {
        Optional<Account> existing = accountRepository.findByCustomerIdAndAccountType(customerId, accountType);
        if (existing.isPresent()) {
            throw new RuntimeException("Account of type " + accountType + " already exists for customer " + customerId);
        }

        switch (accountType) {
            case SAVINGS:
                if (initialDeposit != null && initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
                    throw new RuntimeException("Initial deposit cannot be negative");
                }
                break;
            case CURRENT:
                if (!businessValidationService.validateBusinessAccount(customerId)) {
                    throw new RuntimeException("Business validation failed: customer must maintain minimum balance for 3 months");
                }
                if (initialDeposit == null || initialDeposit.compareTo(CURRENT_MIN_BALANCE) < 0) {
                    throw new RuntimeException("Current account requires minimum balance of 5000");
                }
                break;
            case INVESTMENT:
                var invResult = investmentValidationService.validateInvestment(customerId, initialDeposit != null ? initialDeposit : BigDecimal.ZERO);
                if (!invResult.valid()) {
                    throw new RuntimeException("Investment validation failed: " + invResult.notes());
                }
                break;
        }

        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .customerId(customerId)
                .accountType(accountType)
                .balance(initialDeposit != null ? initialDeposit : BigDecimal.ZERO)
                .status(AccountStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        return accountRepository.save(account);
    }

    public Optional<Account> getAccount(Long accountId) {
        return accountRepository.findById(accountId);
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    public List<Account> getAccountsByCustomer(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    public void updateBalance(Long accountId, BigDecimal newBalance) {
        accountRepository.findById(accountId).ifPresent(acc -> {
            acc.setBalance(newBalance);
            accountRepository.save(acc);
        });
    }

    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8);
    }
}
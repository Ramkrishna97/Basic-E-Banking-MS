package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.Account;
import com.example.basic_e_banking_ms.entity.AccountStatus;
import com.example.basic_e_banking_ms.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class BusinessValidationService {

    private static final BigDecimal MINIMUM_BUSINESS_BALANCE = new BigDecimal("5000.00");
    private static final int MINIMUM_MONTHS_MAINTAINED = 3;

    private final AccountRepository accountRepository;

    @Autowired
    public BusinessValidationService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public boolean validateBusinessAccount(Long customerId) {
        // Check if customer has maintained minimum balance for required duration
        return accountRepository.findByCustomerId(customerId).stream()
                .anyMatch(acc -> acc.getStatus() == AccountStatus.ACTIVE
                        && acc.getBalance().compareTo(MINIMUM_BUSINESS_BALANCE) >= 0
                        && acc.getBusinessValidationDate() != null
                        && acc.getBusinessValidationDate().isBefore(LocalDateTime.now().minusMonths(MINIMUM_MONTHS_MAINTAINED)));
    }

    public boolean validateBalanceMaintained(Account account, BigDecimal requiredBalance, int months) {
        if (account.getBalance().compareTo(requiredBalance) < 0) {
            return false;
        }
        if (account.getBusinessValidationDate() == null) {
            return false;
        }
        return account.getBusinessValidationDate().isBefore(LocalDateTime.now().minusMonths(months));
    }

    public void markBusinessValidationComplete(Account account) {
        account.setBusinessValidationDate(LocalDateTime.now());
        account.setMinimumMaintainedBalance(MINIMUM_BUSINESS_BALANCE);
        accountRepository.save(account);
    }
}
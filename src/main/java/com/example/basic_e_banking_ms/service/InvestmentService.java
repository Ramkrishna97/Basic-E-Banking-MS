package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.Investment;
import com.example.basic_e_banking_ms.entity.InvestmentType;
import com.example.basic_e_banking_ms.repository.AccountRepository;
import com.example.basic_e_banking_ms.repository.InvestmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class InvestmentService {

    private final InvestmentRepository investmentRepository;
    private final AccountRepository accountRepository;
    private final InvestmentValidationService investmentValidationService;

    @Autowired
    public InvestmentService(InvestmentRepository investmentRepository,
                             AccountRepository accountRepository,
                             InvestmentValidationService investmentValidationService) {
        this.investmentRepository = investmentRepository;
        this.accountRepository = accountRepository;
        this.investmentValidationService = investmentValidationService;
    }

    public Investment invest(Long customerId, Long accountId, InvestmentType type, BigDecimal amount, Integer tenureMonths) {
        var validation = investmentValidationService.validateInvestment(customerId, amount);
        if (!validation.valid()) {
            throw new RuntimeException("Investment validation failed: " + validation.notes());
        }

        var account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountId));

        if (!account.getCustomerId().equals(customerId)) {
            throw new RuntimeException("Security violation: account does not belong to customer");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance for investment");
        }

        BigDecimal interestRate = getInterestRate(type, tenureMonths);
        BigDecimal projectedReturn = amount.multiply(interestRate)
                .multiply(BigDecimal.valueOf(tenureMonths != null ? tenureMonths : 12))
                .divide(BigDecimal.valueOf(100 * 12), 2, BigDecimal.ROUND_HALF_UP);

        LocalDateTime maturityDate = LocalDateTime.now().plusMonths(tenureMonths != null ? tenureMonths : 12);

        Investment investment = Investment.builder()
                .customerId(customerId)
                .accountId(accountId)
                .investmentType(type)
                .amount(amount)
                .investedAt(LocalDateTime.now())
                .maturityDate(maturityDate)
                .interestRate(interestRate)
                .projectedReturn(projectedReturn)
                .validated(true)
                .validationNotes(validation.notes())
                .build();

        Investment saved = investmentRepository.save(investment);

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        return saved;
    }

    public List<Investment> getInvestmentsByCustomer(Long customerId) {
        return investmentRepository.findByCustomerId(customerId);
    }

    public InvestmentOptions getAvailableOptions() {
        return new InvestmentOptions(
                List.of(
                        new OptionInfo("MF", "Mutual Fund", "Market-linked returns, moderate risk", "8-12%"),
                        new OptionInfo("FD", "Fixed Deposit", "Fixed returns, low risk", "6-7.5%"),
                        new OptionInfo("RD", "Recurring Deposit", "Monthly savings, low risk", "6-7%"),
                        new OptionInfo("STOCKS", "Stocks", "Direct equity, high risk", "12-18%")
                )
        );
    }

    public record InvestmentOptions(List<OptionInfo> options) {}
    public record OptionInfo(String type, String name, String description, String expectedReturn) {}

    private BigDecimal getInterestRate(InvestmentType type, Integer tenureMonths) {
        return switch (type) {
            case MF -> new BigDecimal("10");
            case FD -> tenureMonths != null && tenureMonths >= 12 ? new BigDecimal("7.5") : new BigDecimal("6.5");
            case RD -> new BigDecimal("7");
            case STOCKS -> new BigDecimal("15");
        };
    }
}
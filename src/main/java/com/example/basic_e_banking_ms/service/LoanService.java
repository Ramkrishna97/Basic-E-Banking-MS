package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.Loan;
import com.example.basic_e_banking_ms.entity.LoanStatus;
import com.example.basic_e_banking_ms.entity.LoanType;
import com.example.basic_e_banking_ms.repository.AccountRepository;
import com.example.basic_e_banking_ms.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final AccountRepository accountRepository;
    private final LoanValidationService loanValidationService;

    @Autowired
    public LoanService(LoanRepository loanRepository,
                       AccountRepository accountRepository,
                       LoanValidationService loanValidationService) {
        this.loanRepository = loanRepository;
        this.accountRepository = accountRepository;
        this.loanValidationService = loanValidationService;
    }

    public Loan applyForLoan(Long customerId, Long accountId, LoanType type, BigDecimal amount, Integer tenureMonths, Integer cibilScore) {
        var validation = loanValidationService.validateLoan(customerId, type, amount, tenureMonths);
        if (!validation.valid()) {
            throw new RuntimeException("Loan validation failed: " + validation.notes());
        }

        var account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountId));

        if (!account.getCustomerId().equals(customerId)) {
            throw new RuntimeException("Security violation: account does not belong to customer");
        }

        BigDecimal approvedAmount = calculateApprovedAmount(type, amount, cibilScore);

        Loan loan = Loan.builder()
                .customerId(customerId)
                .accountId(accountId)
                .loanType(type)
                .requestedAmount(amount)
                .approvedAmount(approvedAmount)
                .status(LoanStatus.APPROVED)
                .appliedAt(LocalDateTime.now())
                .approvedAt(LocalDateTime.now())
                .tenureMonths(tenureMonths)
                .interestRate(getInterestRate(type))
                .cibilScore(cibilScore)
                .validationNotes(validation.notes())
                .pastLoansTimelyClosed(true)
                .balanceMaintained(true)
                .accountTenureValid(true)
                .build();

        return loanRepository.save(loan);
    }

    public List<Loan> getLoansByCustomer(Long customerId) {
        return loanRepository.findByCustomerId(customerId);
    }

    public Loan getLoan(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found: " + loanId));
    }

    public void closeLoan(Long loanId) {
        var loan = getLoan(loanId);
        loan.setStatus(LoanStatus.CLOSED);
        loanRepository.save(loan);
    }

    public LoanLimits getLoanLimits(LoanType type) {
        return new LoanLimits(type, getMaxLimit(type), getInterestRate(type));
    }

    private BigDecimal calculateApprovedAmount(LoanType type, BigDecimal requested, Integer cibilScore) {
        BigDecimal maxLimit = getMaxLimit(type);
        BigDecimal approved = requested.compareTo(maxLimit) <= 0 ? requested : maxLimit;
        if (cibilScore != null && cibilScore < 700) {
            approved = approved.multiply(BigDecimal.valueOf(0.8));
        }
        return approved;
    }

    private BigDecimal getMaxLimit(LoanType type) {
        return switch (type) {
            case HOME -> new BigDecimal("20000000");
            case STUDENT -> new BigDecimal("2000000");
            case PERSONAL -> new BigDecimal("500000");
            case MEDICAL -> new BigDecimal("1000000");
        };
    }

    private BigDecimal getInterestRate(LoanType type) {
        return switch (type) {
            case HOME -> new BigDecimal("8.5");
            case STUDENT -> new BigDecimal("7.0");
            case PERSONAL -> new BigDecimal("12.0");
            case MEDICAL -> new BigDecimal("9.5");
        };
    }

    public record LoanLimits(LoanType type, BigDecimal maxLimit, BigDecimal interestRate) {}
}
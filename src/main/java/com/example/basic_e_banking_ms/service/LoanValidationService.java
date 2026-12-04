package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.CibilScore;
import com.example.basic_e_banking_ms.entity.Loan;
import com.example.basic_e_banking_ms.entity.LoanType;
import com.example.basic_e_banking_ms.repository.CibilScoreRepository;
import com.example.basic_e_banking_ms.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LoanValidationService {

    private static final int MIN_CIBIL_FOR_LOAN = 600;

    private final CibilScoreRepository cibilScoreRepository;
    private final LoanRepository loanRepository;

    @Autowired
    public LoanValidationService(CibilScoreRepository cibilScoreRepository, LoanRepository loanRepository) {
        this.cibilScoreRepository = cibilScoreRepository;
        this.loanRepository = loanRepository;
    }

    public LoanValidationResult validateLoan(Long customerId, LoanType loanType, BigDecimal requestedAmount, Integer tenureMonths) {
        StringBuilder notes = new StringBuilder();
        boolean cibilValid = false;
        boolean pastLoansValid = false;
        boolean balanceValid = false;
        boolean tenureValid = false;

        CibilScore cibil = cibilScoreRepository.findByCustomerId(customerId).orElse(null);
        if (cibil != null && cibil.getScore() >= MIN_CIBIL_FOR_LOAN) {
            cibilValid = true;
            notes.append("CIBIL score acceptable (").append(cibil.getScore()).append("). ");
        } else {
            notes.append("CIBIL score below minimum required (600). ");
        }

        List<Loan> pastLoans = loanRepository.findByCustomerId(customerId);
        long timelyClosed = pastLoans.stream()
                .filter(l -> l.getStatus() == com.example.basic_e_banking_ms.entity.LoanStatus.CLOSED)
                .count();
        if (timelyClosed > 0 || pastLoans.isEmpty()) {
            pastLoansValid = true;
            notes.append("Past loan history acceptable. ");
        } else {
            notes.append("Past loans not timely closed. ");
        }

        BigDecimal maxLimit = getMaxLimit(loanType);
        if (requestedAmount.compareTo(maxLimit) <= 0) {
            balanceValid = true;
            notes.append("Requested amount within limit for ").append(loanType).append(". ");
        } else {
            notes.append("Requested amount exceeds limit of ").append(maxLimit).append(" for ").append(loanType).append(". ");
        }

        if (tenureMonths != null && tenureMonths >= 6 && tenureMonths <= 360) {
            tenureValid = true;
            notes.append("Tenure acceptable. ");
        } else {
            notes.append("Tenure must be between 6 and 360 months. ");
        }

        boolean valid = cibilValid && pastLoansValid && balanceValid && tenureValid;
        return new LoanValidationResult(valid, notes.toString());
    }

    private BigDecimal getMaxLimit(LoanType loanType) {
        return switch (loanType) {
            case HOME -> new BigDecimal("20000000");
            case STUDENT -> new BigDecimal("2000000");
            case PERSONAL -> new BigDecimal("500000");
            case MEDICAL -> new BigDecimal("1000000");
        };
    }

    public record LoanValidationResult(boolean valid, String notes) {}
}
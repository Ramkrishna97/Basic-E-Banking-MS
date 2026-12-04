package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.CibilScore;
import com.example.basic_e_banking_ms.entity.Investment;
import com.example.basic_e_banking_ms.repository.CibilScoreRepository;
import com.example.basic_e_banking_ms.repository.InvestmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InvestmentValidationService {

    private static final int MIN_CIBIL_FOR_INVESTMENT = 650;
    private static final int MIN_PAST_INVESTMENTS = 0;

    private final CibilScoreRepository cibilScoreRepository;
    private final InvestmentRepository investmentRepository;

    @Autowired
    public InvestmentValidationService(CibilScoreRepository cibilScoreRepository,
                                       InvestmentRepository investmentRepository) {
        this.cibilScoreRepository = cibilScoreRepository;
        this.investmentRepository = investmentRepository;
    }

    public InvestmentValidationResult validateInvestment(Long customerId, BigDecimal amount) {
        boolean cibilValid = false;
        boolean historyValid = false;
        StringBuilder notes = new StringBuilder();

        CibilScore cibil = cibilScoreRepository.findByCustomerId(customerId).orElse(null);
        if (cibil != null && cibil.getScore() >= MIN_CIBIL_FOR_INVESTMENT) {
            cibilValid = true;
            notes.append("CIBIL score valid (").append(cibil.getScore()).append("). ");
        } else {
            notes.append("CIBIL score below minimum required (650). ");
        }

        List<Investment> pastInvestments = investmentRepository.findByCustomerId(customerId);
        if (pastInvestments.size() >= MIN_PAST_INVESTMENTS) {
            historyValid = true;
            notes.append("Past investment history acceptable. ");
        } else {
            notes.append("No sufficient investment history. ");
        }

        return new InvestmentValidationResult(cibilValid && historyValid, notes.toString());
    }

    public record InvestmentValidationResult(boolean valid, String notes) {}
}
package com.example.basic_e_banking_ms.dto;

import com.example.basic_e_banking_ms.entity.LoanType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoanRequest {
    private Long customerId;
    private Long accountId;
    private LoanType loanType;
    private BigDecimal requestedAmount;
    private Integer tenureMonths;
    private Integer cibilScore;
}
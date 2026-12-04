package com.example.basic_e_banking_ms.dto;

import com.example.basic_e_banking_ms.entity.InvestmentType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InvestmentRequest {
    private Long customerId;
    private Long accountId;
    private InvestmentType investmentType;
    private BigDecimal amount;
    private Integer tenureMonths;
}
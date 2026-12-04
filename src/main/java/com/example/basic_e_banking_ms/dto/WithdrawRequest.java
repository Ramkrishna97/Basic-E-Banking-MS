package com.example.basic_e_banking_ms.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WithdrawRequest {
    private Long accountId;
    private Long customerId;
    private BigDecimal amount;
    private String description;
    private String sourceAccountNumber;
}
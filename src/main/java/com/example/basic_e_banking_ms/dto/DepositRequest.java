package com.example.basic_e_banking_ms.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositRequest {
    private Long accountId;
    private BigDecimal amount;
    private String description;
    private String sourceAccountNumber;
    private String sourceCustomerName;
    private String sourceOrganization;
}
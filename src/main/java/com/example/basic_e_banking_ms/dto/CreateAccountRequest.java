package com.example.basic_e_banking_ms.dto;

import com.example.basic_e_banking_ms.entity.AccountType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateAccountRequest {
    private Long customerId;
    private AccountType accountType;
    private BigDecimal initialDeposit;
    private String businessRegistrationNumber;
    private Integer cibilScore;
}
package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.dto.WithdrawRequest;
import com.example.basic_e_banking_ms.entity.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

@Service
public class CreditService {

    private final TransactionService transactionService;

    @Autowired
    public CreditService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    public Transaction withdraw(WithdrawRequest request) {
        return transactionService.withdraw(
                request.getAccountId(),
                request.getCustomerId(),
                request.getAmount(),
                request.getDescription()
        );
    }

    public boolean validateWithdraw(Long accountId, Long customerId, BigDecimal amount) {
        try {
            transactionService.getAvailableBalance(accountId);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

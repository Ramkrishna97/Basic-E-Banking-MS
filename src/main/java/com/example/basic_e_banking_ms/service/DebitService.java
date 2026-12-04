package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.dto.DepositRequest;
import com.example.basic_e_banking_ms.entity.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class DebitService {

    private final TransactionService transactionService;

    @Autowired
    public DebitService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    public Transaction debit(DepositRequest request) {
        return transactionService.deposit(
                request.getAccountId(),
                request.getAmount(),
                request.getDescription(),
                request.getSourceAccountNumber(),
                request.getSourceCustomerName(),
                request.getSourceOrganization()
        );
    }
}

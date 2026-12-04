package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.Account;
import com.example.basic_e_banking_ms.entity.Transaction;
import com.example.basic_e_banking_ms.entity.TransactionStatus;
import com.example.basic_e_banking_ms.entity.TransactionType;
import com.example.basic_e_banking_ms.repository.AccountRepository;
import com.example.basic_e_banking_ms.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private static final BigDecimal HIGH_AMOUNT_THRESHOLD = new BigDecimal("100000.00");

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;

    @Autowired
    public TransactionService(TransactionRepository transactionRepository,
                              AccountRepository accountRepository,
                              AccountService accountService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.accountService = accountService;
    }

    public Transaction withdraw(Long accountId, Long customerId, BigDecimal amount, String description) {
        var accountOpt = accountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            throw new RuntimeException("Account not found: " + accountId);
        }

        var account = accountOpt.get();
        if (!account.getCustomerId().equals(customerId)) {
            throw new RuntimeException("Security violation: account does not belong to customer");
        }

        BigDecimal availableBalance = account.getBalance();
        List<Transaction> pending = transactionRepository.findByAccountIdAndStatus(accountId, TransactionStatus.PENDING);
        BigDecimal pendingAmount = pending.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal availableAfterPending = availableBalance.subtract(pendingAmount);
        if (amount.compareTo(availableAfterPending) > 0) {
            throw new RuntimeException("Insufficient balance. Available: " + availableAfterPending);
        }

        boolean highAmount = amount.compareTo(HIGH_AMOUNT_THRESHOLD) > 0;
        boolean securityVerified = !highAmount;

        Transaction transaction = Transaction.builder()
                .transactionReference("TXN" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6))
                .accountId(accountId)
                .customerId(customerId)
                .transactionType(TransactionType.CREDIT)
                .amount(amount)
                .balanceAfter(availableBalance.subtract(amount))
                .status(securityVerified ? TransactionStatus.COMPLETED : TransactionStatus.PENDING)
                .transactionDate(LocalDateTime.now())
                .description(description)
                .highAmount(highAmount)
                .securityVerified(securityVerified)
                .build();

        Transaction saved = transactionRepository.save(transaction);

        if (securityVerified) {
            accountService.updateBalance(accountId, availableBalance.subtract(amount));
        }

        return saved;
    }

    public Transaction deposit(Long accountId, BigDecimal amount, String description,
                               String sourceAccountNumber, String sourceCustomerName, String sourceOrganization) {
        var accountOpt = accountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            throw new RuntimeException("Account not found: " + accountId);
        }

        var account = accountOpt.get();
        BigDecimal currentBalance = account.getBalance();
        BigDecimal newBalance = currentBalance.add(amount);

        Transaction transaction = Transaction.builder()
                .transactionReference("TXN" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6))
                .accountId(accountId)
                .customerId(account.getCustomerId())
                .transactionType(TransactionType.DEBIT)
                .amount(amount)
                .balanceAfter(newBalance)
                .status(TransactionStatus.COMPLETED)
                .transactionDate(LocalDateTime.now())
                .description(description)
                .sourceAccountNumber(sourceAccountNumber)
                .targetAccountNumber(account.getAccountNumber())
                .highAmount(false)
                .securityVerified(true)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        accountService.updateBalance(accountId, newBalance);
        return saved;
    }

    public List<Transaction> getTransactionsByAccount(Long accountId) {
        return transactionRepository.findByAccountId(accountId);
    }

    public List<Transaction> getTransactionsByCustomer(Long customerId) {
        return transactionRepository.findByCustomerId(customerId);
    }

    public BigDecimal getAvailableBalance(Long accountId) {
        return accountRepository.findById(accountId)
                .map(Account::getBalance)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountId));
    }
}
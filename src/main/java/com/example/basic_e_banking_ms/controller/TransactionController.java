package com.example.basic_e_banking_ms.controller;

import com.example.basic_e_banking_ms.dto.ApiResponse;
import com.example.basic_e_banking_ms.dto.DepositRequest;
import com.example.basic_e_banking_ms.dto.WithdrawRequest;
import com.example.basic_e_banking_ms.entity.Transaction;
import com.example.basic_e_banking_ms.service.CreditService;
import com.example.basic_e_banking_ms.service.DebitService;
import com.example.basic_e_banking_ms.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final CreditService creditService;
    private final DebitService debitService;
    private final TransactionService transactionService;

    @Autowired
    public TransactionController(CreditService creditService,
                                 DebitService debitService,
                                 TransactionService transactionService) {
        this.creditService = creditService;
        this.debitService = debitService;
        this.transactionService = transactionService;
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<Transaction>> withdraw(@RequestBody WithdrawRequest request) {
        try {
            Transaction tx = creditService.withdraw(request);
            return ResponseEntity.ok(ApiResponse.success("Withdrawal processed", tx));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<Transaction>> deposit(@RequestBody DepositRequest request) {
        try {
            Transaction tx = debitService.debit(request);
            return ResponseEntity.ok(ApiResponse.success("Deposit processed", tx));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<ApiResponse<List<Transaction>>> getTransactionsByAccount(@PathVariable Long accountId) {
        List<Transaction> txs = transactionService.getTransactionsByAccount(accountId);
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved", txs));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<Transaction>>> getTransactionsByCustomer(@PathVariable Long customerId) {
        List<Transaction> txs = transactionService.getTransactionsByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved", txs));
    }

    @GetMapping("/balance/{accountId}")
    public ResponseEntity<ApiResponse<BigDecimal>> getAvailableBalance(@PathVariable Long accountId) {
        try {
            BigDecimal balance = transactionService.getAvailableBalance(accountId);
            return ResponseEntity.ok(ApiResponse.success("Balance retrieved", balance));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/validate/{accountId}")
    public ResponseEntity<ApiResponse<Boolean>> validateWithdraw(@RequestParam Long accountId,
                                                                 @RequestParam Long customerId,
                                                                 @RequestParam BigDecimal amount) {
        boolean valid = creditService.validateWithdraw(accountId, customerId, amount);
        return ResponseEntity.ok(ApiResponse.success("Validation complete", valid));
    }
}
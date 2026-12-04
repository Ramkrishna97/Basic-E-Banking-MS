package com.example.basic_e_banking_ms.controller;

import com.example.basic_e_banking_ms.dto.ApiResponse;
import com.example.basic_e_banking_ms.dto.CreateAccountRequest;
import com.example.basic_e_banking_ms.entity.Account;
import com.example.basic_e_banking_ms.entity.AccountType;
import com.example.basic_e_banking_ms.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    @Autowired
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Account>> createAccount(@RequestBody CreateAccountRequest request) {
        try {
            Account account = accountService.createAccount(
                    request.getCustomerId(),
                    request.getAccountType(),
                    request.getInitialDeposit()
            );
            return ResponseEntity.ok(ApiResponse.success("Account created successfully", account));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Account>> getAccount(@PathVariable Long id) {
        return accountService.getAccount(id)
                .map(acc -> ResponseEntity.ok(ApiResponse.success("Account found", acc)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<Account>>> getAccountsByCustomer(@PathVariable Long customerId) {
        List<Account> accounts = accountService.getAccountsByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success("Accounts retrieved", accounts));
    }

    @GetMapping("/customer/{customerId}/type/{accountType}")
    public ResponseEntity<ApiResponse<Account>> getAccountByType(@PathVariable Long customerId,
                                                                  @PathVariable AccountType accountType) {
        return accountService.getAccountsByCustomer(customerId).stream()
                .filter(acc -> acc.getAccountType() == accountType)
                .findFirst()
                .map(acc -> ResponseEntity.ok(ApiResponse.success("Account found", acc)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<ApiResponse<BigDecimal>> getBalance(@PathVariable Long id) {
        try {
            BigDecimal balance = accountService.getAccountsByCustomer(null).isEmpty()
                    ? BigDecimal.ZERO
                    : accountService.getAccountsByCustomer(null).stream()
                    .filter(a -> a.getId().equals(id))
                    .findFirst()
                    .map(Account::getBalance)
                    .orElseThrow(() -> new RuntimeException("Account not found"));
            return ResponseEntity.ok(ApiResponse.success("Balance retrieved", balance));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
package com.example.basic_e_banking_ms.controller;

import com.example.basic_e_banking_ms.dto.ApiResponse;
import com.example.basic_e_banking_ms.dto.LoanRequest;
import com.example.basic_e_banking_ms.entity.Loan;
import com.example.basic_e_banking_ms.entity.LoanType;
import com.example.basic_e_banking_ms.service.LoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    @Autowired
    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Loan>> applyForLoan(@RequestBody LoanRequest request) {
        try {
            Loan loan = loanService.applyForLoan(
                    request.getCustomerId(),
                    request.getAccountId(),
                    request.getLoanType(),
                    request.getRequestedAmount(),
                    request.getTenureMonths(),
                    request.getCibilScore()
            );
            return ResponseEntity.ok(ApiResponse.success("Loan application processed", loan));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<Loan>>> getLoansByCustomer(@PathVariable Long customerId) {
        List<Loan> loans = loanService.getLoansByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success("Loans retrieved", loans));
    }

    @GetMapping("/{loanId}")
    public ResponseEntity<ApiResponse<Loan>> getLoan(@PathVariable Long loanId) {
        try {
            Loan loan = loanService.getLoan(loanId);
            return ResponseEntity.ok(ApiResponse.success("Loan found", loan));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{loanId}/close")
    public ResponseEntity<ApiResponse<Void>> closeLoan(@PathVariable Long loanId) {
        try {
            loanService.closeLoan(loanId);
            return ResponseEntity.ok(ApiResponse.success("Loan closed", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/limits/{loanType}")
    public ResponseEntity<ApiResponse<LoanService.LoanLimits>> getLoanLimits(@PathVariable LoanType loanType) {
        return ResponseEntity.ok(ApiResponse.success("Loan limits", loanService.getLoanLimits(loanType)));
    }
}
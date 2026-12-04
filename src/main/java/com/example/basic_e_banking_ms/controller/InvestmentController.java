package com.example.basic_e_banking_ms.controller;

import com.example.basic_e_banking_ms.dto.ApiResponse;
import com.example.basic_e_banking_ms.dto.InvestmentRequest;
import com.example.basic_e_banking_ms.entity.Investment;
import com.example.basic_e_banking_ms.entity.InvestmentType;
import com.example.basic_e_banking_ms.service.InvestmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/investments")
public class InvestmentController {

    private final InvestmentService investmentService;

    @Autowired
    public InvestmentController(InvestmentService investmentService) {
        this.investmentService = investmentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Investment>> invest(@RequestBody InvestmentRequest request) {
        try {
            Investment investment = investmentService.invest(
                    request.getCustomerId(),
                    request.getAccountId(),
                    request.getInvestmentType(),
                    request.getAmount(),
                    request.getTenureMonths()
            );
            return ResponseEntity.ok(ApiResponse.success("Investment created", investment));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<Investment>>> getInvestmentsByCustomer(@PathVariable Long customerId) {
        List<Investment> investments = investmentService.getInvestmentsByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success("Investments retrieved", investments));
    }

    @GetMapping("/options")
    public ResponseEntity<ApiResponse<InvestmentService.InvestmentOptions>> getAvailableOptions() {
        return ResponseEntity.ok(ApiResponse.success("Investment options", investmentService.getAvailableOptions()));
    }
}
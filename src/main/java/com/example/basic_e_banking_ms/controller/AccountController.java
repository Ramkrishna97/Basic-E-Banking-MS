package com.example.basic_e_banking_ms.controller;

import com.example.basic_e_banking_ms.entity.Account;
import com.example.basic_e_banking_ms.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/account/")
public class AccountController {
    @Autowired
    private AccountService accountService;
    
    @PostMapping("save")
    public void saveAccount(@RequestBody Account account, @RequestParam(required = false) Integer customerId){
        accountService.saveAccount(account, customerId);
    }
    @PutMapping("update/{id}")
    public Account updateAccount(@PathVariable long id, @RequestBody Account account, @RequestParam(required = false) Integer customerId){
        return accountService.updateAccount(id, account, customerId);
    }
    @GetMapping("all")
    public List<Account> showAll(){
        return accountService.showAccounts();
    }
    
    @DeleteMapping("deleteAll")
    public void deleteAll(){
        accountService.deleteAll();
    }
}

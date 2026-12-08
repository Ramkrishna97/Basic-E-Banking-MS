package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.Account;
import com.example.basic_e_banking_ms.repository.AccountRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Slf4j
@Service
public class AccountService {
    @Autowired
    private AccountRepository repository;

    public void saveAccount(Account acc){
        if (acc.getCreatedAt() == null) {
            acc.setCreatedAt(LocalDateTime.now());
        }
        repository.save(acc);
    }

    public List<Account> showAccounts(){
        return repository.findAll();
    }
    public Optional<Account> showAccount(long id){
        return repository.findById(id);
    }
    public void deleteAll(){
        repository.deleteAll();
    }

    public Account updateAccount(long id, Account acc){
        try {
            Optional<Account> existingAccount = repository.findById(id);
            if (existingAccount.isPresent()) {
                Account existing = existingAccount.get();
                Account updated = Account.builder()
                        .id(existing.getId())
                        .accountNumber(acc.getAccountNumber())
                        .accountType(acc.getAccountType())
                        .balance(acc.getBalance())
                        .status(acc.getStatus())
                        .createdAt(existing.getCreatedAt())
                        .build();
                return repository.save(updated);
            } else {
                log.error("Account not found with id: {}", id);
                return null;
            }
        } catch (Exception e) {
            log.error("Exception occurred while updating account with id: {}", id, e);
            return null;
        }
    }
}

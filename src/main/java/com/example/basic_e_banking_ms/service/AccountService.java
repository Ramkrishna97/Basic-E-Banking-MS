package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.Account;
import com.example.basic_e_banking_ms.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AccountService {
    @Autowired
    private AccountRepository repository;
    public void createAccount(Account acc){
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
}

package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.Account;
import com.example.basic_e_banking_ms.entity.Customer;
import com.example.basic_e_banking_ms.repository.AccountRepository;
import com.example.basic_e_banking_ms.repository.CustomerRepository;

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

    @Autowired
    private CustomerRepository customerRepository;

    public void saveAccount(Account acc, Integer customerId){
        if (acc.getCreatedAt() == null) {
            acc.setCreatedAt(LocalDateTime.now());
        }
        if (acc.getCustomer() != null) {
            Customer customer = customerRepository.save(acc.getCustomer());
            acc.setCustomer(customer);
        } else if (customerId != null) {
            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));
            acc.setCustomer(customer);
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

    public Account updateAccount(long id, Account acc, Integer customerId){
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
                        .customer(customerId != null ? customerRepository.findById(customerId)
                                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId))
                                : existing.getCustomer())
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

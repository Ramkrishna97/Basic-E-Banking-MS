package com.example.basic_e_banking_ms.repository;

import com.example.basic_e_banking_ms.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Map;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long>{
    Map<Object, Object> findById(Optional<Account> id);
}

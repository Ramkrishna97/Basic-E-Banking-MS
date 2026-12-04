package com.example.basic_e_banking_ms.repository;

import com.example.basic_e_banking_ms.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer , Integer> {
}

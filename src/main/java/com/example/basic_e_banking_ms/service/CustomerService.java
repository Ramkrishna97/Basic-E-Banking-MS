package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.Customer;
import com.example.basic_e_banking_ms.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository repo;

    @Autowired
    public CustomerService(CustomerRepository repo) {
        this.repo = repo;
    }

    public void createCustomer(Customer customer){
        repo.save(customer);
    }
    public List<Customer> showAllCustomers(){
        return repo.findAll();
    }
    public void updateCustomer(Customer customer){
        repo.save(customer);
    }
    public void deleteCustomerById(Integer id){
        repo.deleteById(id);
    }
    public void deleteAllCustomers(){
        repo.deleteAll();
    }
}

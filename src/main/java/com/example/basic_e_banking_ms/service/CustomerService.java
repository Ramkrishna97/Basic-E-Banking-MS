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
    public Customer updateCustomer(Integer id, Customer customer){
        return repo.findById(id).map(customerEntity -> {
            Customer updated = Customer.builder()
                    .id(customerEntity.getId())
                    .customerName(customer.getCustomerName() != null ? customer.getCustomerName() : customerEntity.getCustomerName())
                    .customerEmail(customer.getCustomerEmail() != null ? customer.getCustomerEmail() : customerEntity.getCustomerEmail())
                    .customeraddress(customer.getCustomeraddress() != null ? customer.getCustomeraddress() : customerEntity.getCustomeraddress())
                    .dob(customer.getDob() != null ? customer.getDob() : customerEntity.getDob())
                    .phoneNumber(customer.getPhoneNumber() != null ? customer.getPhoneNumber() : customerEntity.getPhoneNumber())
                    .build();
            return repo.save(updated);
        }).orElseThrow(() -> new RuntimeException("Customer not found with ID: " + id));
    }
    public void deleteCustomerById(Integer id){
        repo.deleteById(id);
    }
    public void deleteAllCustomers(){
        repo.deleteAll();
    }
}

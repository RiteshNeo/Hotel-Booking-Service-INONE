package com.example.hotel.controller;

import com.example.hotel.entity.Customer;
import com.example.hotel.exception.NotFoundException;
import com.example.hotel.repository.CustomerRepository;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository customerRepo;

    public CustomerController(CustomerRepository customerRepo) {
        this.customerRepo = customerRepo;
    }

    @PostMapping
    public Customer create(@Valid @RequestBody Customer c) {
        return customerRepo.save(c);
    }

    @GetMapping
    public List<Customer> all() {
        return customerRepo.findAll();
    }

    @GetMapping("/{id}")
    public Customer one(@PathVariable Long id) {
        return customerRepo.findById(id).orElseThrow(() -> new NotFoundException("Customer not found: " + id));
    }
}

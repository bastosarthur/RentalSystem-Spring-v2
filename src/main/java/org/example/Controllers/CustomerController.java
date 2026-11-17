package org.example.Controllers;

import org.example.DAOs.CustUpdateRequest;
import org.example.DAOs.CustomerRegistRequest;
import org.example.DAOs.CustomerRequestResponse;
import org.example.RentalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private RentalService service;

    public CustomerController(RentalService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(@RequestBody CustomerRegistRequest request) {

        int success = service.registerCustomer(request);

        switch (success) {
            case -1 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Cpf already registered.");
            }
            case -2 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already registered.");
            }
            case -3 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Phone already registered");
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED).body("Customer registered successfully");
    }

    @GetMapping("/search/{cpf}")
    public ResponseEntity<?> searchCustomerByCpf(@PathVariable String cpf) {

        CustomerRequestResponse customer = service.searchCustomer(cpf);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found.");
        }
        return ResponseEntity.status(HttpStatus.OK).body(customer);

    }

    @PutMapping("/update/email/{cpf}")
    public ResponseEntity<?> updateCustomerEmail(@PathVariable String cpf, @RequestBody CustUpdateRequest request) {

        int success = service.updateCustomerEmail(cpf, request.getEmail());

        if (success == -1) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found.");
        } else if (success == -2) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("New email address is null.");
        } else if (success == -3) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Same email address");
        }

        return ResponseEntity.status(HttpStatus.OK).body("Customer's email updated successfully");
    }

    @PutMapping("/update/phone/{cpf}")
    public ResponseEntity<?> updateCustomerPhone(@PathVariable String cpf, @RequestBody CustUpdateRequest request) {

        int success = service.updateCustomerPhone(cpf, request.getPhone());

        if (success == -1) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found");
        } else if (success == -2) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Same phone number");
        }

        return ResponseEntity.status(HttpStatus.OK).body("Customer's phone updated successfully");
    }
}

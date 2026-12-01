package org.example.Controllers;

import org.example.DTOs.CustUpdateRequest;
import org.example.DTOs.CustomerRegistRequest;
import org.example.DTOs.CustomerRequest;
import org.example.DTOs.CustomerResponse;
import org.example.RentalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

        return ResponseEntity.status(HttpStatus.CREATED).body("Customer registered successfully");
    }

    @PostMapping("/search/cpf")
    public ResponseEntity<?> searchCustomerByCpf(@RequestBody CustomerRequest request) {

        CustomerResponse customer = service.searchCustomer(request.getCpf());
        return ResponseEntity.status(HttpStatus.OK).body(customer);
    }

    @PutMapping("/update/email")
    public ResponseEntity<?> updateCustomerEmail(@RequestBody CustUpdateRequest request) {

        int success = service.updateCustomerEmail(request.getCpf(), request.getEmail());

        if (success == -1) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found.");
        } else if (success == -2) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("New email address is null.");
        } else if (success == -3) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Same email address");
        }

        return ResponseEntity.status(HttpStatus.OK).body("Customer's email updated successfully");
    }

    @PutMapping("/update/phone/")
    public ResponseEntity<?> updateCustomerPhone(@RequestBody CustUpdateRequest request) {

        int success = service.updateCustomerPhone(request.getCpf(), request.getPhone());

        return ResponseEntity.status(HttpStatus.OK).body("Customer's phone updated successfully");
    }
}

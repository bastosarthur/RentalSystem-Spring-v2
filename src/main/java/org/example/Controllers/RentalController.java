package org.example.Controllers;

import org.example.DTOs.RentalRegistRequest;
import org.example.DTOs.RentalResponse;
import org.example.DTOs.RentalReturnDateUpdate;
import org.example.RentalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/rentals")
public class RentalController {

    private final RentalService service;

    public RentalController(RentalService service) {
        this.service = service;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("RentalController has been initialized successfully");
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerRental(@RequestBody RentalRegistRequest request) {

        int rentalId = service.registerRental(
                request.getCpf(), request.getCarPlateList(), request.getInitialDate(), request.getReturnDate());

        switch (rentalId) {
            case -1 -> {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found");
            }
            case -2 -> {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Car(s) not found.");
            }
            case -3 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Invalid Rental date");
            }
            case -4 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Invalid rental status.");
            }
            case -5 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Customer already has an active rental.");
            }
            case -6 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Car(s) already has an active rental");
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(rentalId);
    }

    @PutMapping("/cancel/{rentalId}")
    public ResponseEntity<?> cancelRental(@PathVariable int rentalId) {

        int success = service.cancelRental(rentalId);
        switch (success) {
            case -1 -> {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Rental not found.");
            }
            case -2 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Rental already canceled.");
            }
            case -3 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Rental already completed, can`t be canceled.");
            }
        }

        return ResponseEntity.status(HttpStatus.OK).body("Rental canceled successfully");
    }

    @PutMapping("/complete/{rentalId}")
    public ResponseEntity<?> completeRental(@PathVariable int rentalId) {

        int success = service.completeRental(rentalId);
        switch (success) {
            case -1 -> {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Rental not found.");
            }
            case -2 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Rental is not active in order to be completed");
            }
            case -3 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                        "Today is not the rental original return date. Please change return date and it will " +
                                "automatically adjust the total price before completing the rental");
            }
        }
        return ResponseEntity.status(HttpStatus.OK).body("Rental completed successfully.");
    }

    @GetMapping("/search/{rentalId}")
    public ResponseEntity<?> searchRental(@PathVariable int rentalId) {

        RentalResponse rentalResponse = service.searchRental(rentalId);

        if (rentalResponse == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Rental not found");
        }
        return ResponseEntity.status(HttpStatus.OK).body(rentalResponse);
    }

    @GetMapping("/search/date/{date}")
    public ResponseEntity<?> rentalsByDate(@RequestParam LocalDate date) {

        List<RentalResponse> rentalList = service.rentalByDate(date);

        return ResponseEntity.status(HttpStatus.OK).body(rentalList);
    }

    @GetMapping("/search/initialdate/{date}")
    public ResponseEntity<?> rentalsByInitialDate(@RequestParam LocalDate date) {

        List<RentalResponse> rentalList = service.rentalsByInitialDate(date);

        return ResponseEntity.status(HttpStatus.OK).body(rentalList);
    }

    @GetMapping("/search/returndate/{date}")
    public ResponseEntity<?> rentalsByReturnDate(@RequestParam LocalDate date) {

        List<RentalResponse> rentalList = service.rentalsByReturnDate(date);

        return ResponseEntity.status(HttpStatus.OK).body(rentalList);
    }

    @GetMapping("/search/status")
    public ResponseEntity<?> rentalsByStatus(@RequestParam String status) {

        List<RentalResponse> rentalsByStatus = service.rentalsByStatus(status);

        return ResponseEntity.status(HttpStatus.OK).body(rentalsByStatus);
    }

    @GetMapping("/reports/avgrentalprice")
    public ResponseEntity<?> avgRentalPrice() {

        BigDecimal avgRentalPrice = service.avgRentalPrice();

        return ResponseEntity.status(HttpStatus.OK).body(avgRentalPrice);
    }

    @GetMapping("/reports/rentalscount")
    public ResponseEntity<?> rentalsCount() {

        Long rentalsCount = service.rentalCount();

        return ResponseEntity.status(HttpStatus.OK).body(rentalsCount);
    }

    @GetMapping("/search/cpf")
    public ResponseEntity<?> rentalsByCpf(@RequestParam String cpf) {

        List<RentalResponse> responseList = service.rentalsByCpf(cpf);

        if (responseList == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found.");
        }

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/search/byname/name")
    public ResponseEntity<?> rentalsByName(@RequestParam String name) {

        List<RentalResponse> responseList = service.rentalsByName(name);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @PutMapping("/update/returndate")
    public ResponseEntity<?> changeReturnDate(@RequestBody RentalReturnDateUpdate request) {

        int success = service.changeReturnDate(request.getRentalId(), request.getDate());

        switch (success) {
            case -1 -> {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Rental not found.");
            }
            case -2 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Rental already canceled or completed," +
                        "can't change return date.");
            }
            case -3 -> {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Same return date");
            }
            default -> {
                return ResponseEntity.status(HttpStatus.OK).body("Rental's return date has been modified. " +
                        "Check RentalID: " + success + " for new total price");
            }
        }
    }

    @GetMapping("/reports/{avgrentalprice}")
    public ResponseEntity<?> customerAvgRentalPrice(@RequestParam String cpf) {

        BigDecimal avgRentalPrice = service.avgRentalPriceByCustomer(cpf);

        if (avgRentalPrice == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found."); // Status 404
        }

        return ResponseEntity.status(HttpStatus.OK).body(avgRentalPrice);
    }

    @GetMapping("/reports/avgrentaldays")
    public ResponseEntity<?> AvgRentalDays() {

        Double avgRentalDays = service.avgRentalDays();

        return ResponseEntity.status(HttpStatus.OK).body(avgRentalDays);
    }

    @GetMapping("/reports/customeravgrentaldays/{cpf}")
    public ResponseEntity<?> customerAvgRentalDays(@RequestParam String cpf) {

        Double customerAvgRentalDays = service.avgRentalDaysByCustomer(cpf);

        if (customerAvgRentalDays == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found.");
        }

        return ResponseEntity.status(HttpStatus.OK).body(customerAvgRentalDays);
    }
}

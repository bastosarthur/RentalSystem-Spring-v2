package org.example.Controllers;

import org.example.DTOs.*;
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

        return ResponseEntity.status(HttpStatus.CREATED).body(rentalId);
    }

    @PutMapping("/cancel/{rentalId}")
    public ResponseEntity<?> cancelRental(@PathVariable int rentalId) {

        int success = service.cancelRental(rentalId);
        return ResponseEntity.status(HttpStatus.OK).body("Rental canceled successfully");
    }

    @PutMapping("/complete/{rentalId}")
    public ResponseEntity<?> completeRental(@PathVariable int rentalId) {

        int success = service.completeRental(rentalId);
        return ResponseEntity.status(HttpStatus.OK).body("Rental completed successfully.");
    }

    @GetMapping("/search/{rentalId}")
    public ResponseEntity<?> searchRental(@PathVariable int rentalId) {

        RentalResponse rentalResponse = service.searchRental(rentalId);

        return ResponseEntity.status(HttpStatus.OK).body(rentalResponse);
    }

    @GetMapping("/search/date")
    public ResponseEntity<?> rentalsByDate(@RequestParam LocalDate date) {

        List<RentalResponse> rentalList = service.rentalByDate(date);

        return ResponseEntity.status(HttpStatus.OK).body(rentalList);
    }

    @GetMapping("/search/initialdate/date")
    public ResponseEntity<?> rentalsByInitialDate(@RequestParam LocalDate date) {

        List<RentalResponse> rentalList = service.rentalsByInitialDate(date);

        return ResponseEntity.status(HttpStatus.OK).body(rentalList);
    }

    @GetMapping("/search/returndate/date")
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

    @PostMapping("/search/cpf")
    public ResponseEntity<?> rentalsByCpf(@RequestBody CustomerRequest request) {

        List<RentalResponse> responseList = service.rentalsByCpf(request.getCpf());

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @PostMapping("/search/name")
    public ResponseEntity<?> rentalsByName(@RequestBody CustomerRequest request) {

        List<RentalResponse> responseList = service.rentalsByName(request.getName());

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @PutMapping("/update/returndate")
    public ResponseEntity<?> changeReturnDate(@RequestBody RentalReturnDateUpdate request) {

        int success = service.changeReturnDate(request.getRentalId(), request.getDate());


        return ResponseEntity.status(HttpStatus.OK).body(
                "Rental's return date has been modified. \n" +
                "Check RentalID: " + success + " for new total price");

    }

    @PostMapping("/reports/customeravgrentalprice")
    public ResponseEntity<?> customerAvgRentalPrice(@RequestBody CustomerRequest request) {

        BigDecimal avgRentalPrice = service.avgRentalPriceByCustomer(request.getCpf());

        return ResponseEntity.status(HttpStatus.OK).body(avgRentalPrice);
    }

    @GetMapping("/reports/avgrentaldays")
    public ResponseEntity<?> AvgRentalDays() {

        Double avgRentalDays = service.avgRentalDays();

        return ResponseEntity.status(HttpStatus.OK).body(avgRentalDays);
    }

    @PostMapping("/reports/customeravgrentaldays")
    public ResponseEntity<?> customerAvgRentalDays(@RequestBody CustomerRequest request) {

        Double customerAvgRentalDays = service.avgRentalDaysByCustomer(request.getCpf());

        return ResponseEntity.status(HttpStatus.OK).body(customerAvgRentalDays);
    }
}

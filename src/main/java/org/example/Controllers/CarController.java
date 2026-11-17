package org.example.Controllers;

import org.example.DTOs.CarRegistrationRequest;
import org.example.DTOs.CarRequestResponse;
import org.example.Entities.Car;
import org.example.Entities.Feature;
import org.example.RentalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/cars")
public class CarController {

    private final RentalService rentalService;

    public CarController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @PostConstruct
    public void intialize() {
        System.out.println("CarController has been initialized successfully");
    }

    @PostMapping("/features")
    public ResponseEntity<?> persistFeature(@RequestBody Feature feature) {

        int featureId = rentalService.persistFeature(feature);

        if (featureId == -1) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Feature already registered");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(featureId);
    }

    @PostMapping("/registercar")
    public ResponseEntity<?> persistCar(@RequestBody CarRegistrationRequest request) {

        int success = rentalService.registerCar(request.getCar(), request.getFeaturesId());

        if (success == -1) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Car already registered.");
        } else {
            return ResponseEntity.status(HttpStatus.CREATED).body("Car registered successfully");
        }
    }

    @GetMapping("/search/{registdate}")
    public ResponseEntity<?> carsByRegistDate(@RequestParam LocalDate registdate) {

        List<CarRequestResponse> carsByRegistDate = rentalService.searchCarByRegistDate(registdate);

        return ResponseEntity.status(HttpStatus.OK).body(carsByRegistDate);
    }

    @GetMapping("/searchplate/{plate}")
    public ResponseEntity<?> searchCar(@RequestParam String plate) {

        CarRequestResponse car = rentalService.searchCar(plate);

        if (car == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Car not found.");
        }

        return ResponseEntity.status(HttpStatus.OK).body(car);
    }


}

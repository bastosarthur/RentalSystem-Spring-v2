package org.example.Exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FeatureAlreadyRegisteredException.class)
    public ResponseEntity<String> handleFeatureAlreadyRegistered(FeatureAlreadyRegisteredException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(CarAlreadyRegisteredException.class)
    public ResponseEntity<String> handleCarAlreadyRegistered(CarAlreadyRegisteredException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(FeatureNotFoundException.class)
    public ResponseEntity<String> handleFeatureNotFound(FeatureNotFoundException exception) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(CarNotFoundException.class)
    public ResponseEntity<String> handleCarNotFound(CarNotFoundException exception) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(CustomerAlreadyRegisteredException.class)
    public ResponseEntity<String> handleCustomerAlreadyRegistered(CustomerAlreadyRegisteredException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ResponseEntity<String> handleEmailAlreadyRegistered(EmailAlreadyRegisteredException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(PhoneAlreadyRegisteredException.class)
    public ResponseEntity<String> handlePhoneAlreadyRegistered(PhoneAlreadyRegisteredException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<String> handleCustomerNotFound(CustomerNotFoundException exception) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(NullEmailException.class)
    public ResponseEntity<String> handleNullEmailUpdate(NullEmailException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage()); // Status 400
    }

    @ExceptionHandler(SameEmailUpdateException.class)
    public ResponseEntity<String> handleSameEmailUpdate(SameEmailUpdateException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(SamePhoneUpdateException.class)
    public ResponseEntity<String> handleSamePhoneUpdate(SamePhoneUpdateException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(CustomerAlreadyHasRentalException.class)
    public ResponseEntity<String> handleCustomerHasActiveRental(CustomerAlreadyHasRentalException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(CarAlreadyRentedException.class)
    public ResponseEntity<String> handleCarAlreadyRented(CarAlreadyRentedException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(InvalidRentalDateException.class)
    public ResponseEntity<String> handleInvalidRentalDate(InvalidRentalDateException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage()); // Status 400
    }

    @ExceptionHandler(InvalidRentalStatusException.class)
    public ResponseEntity<String> handleInvalidRentalStatus(InvalidRentalStatusException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage()); // Status 400
    }

    @ExceptionHandler(RentalAlreadyCanceledException.class)
    public ResponseEntity<String> handleRentalAlreadyCanceled(RentalAlreadyCanceledException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(RentalAlreadyCompletedException.class)
    public ResponseEntity<String> handleRentalAlreadyCompleted(RentalAlreadyCompletedException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(RentalNotActiveException.class)
    public ResponseEntity<String> handleRentalNotActive(RentalNotActiveException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(ReturnDateUpdateCanceledCompletedException.class)
    public ResponseEntity<String> handleReturnDateUpdateCanceledCompleted(ReturnDateUpdateCanceledCompletedException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(SameReturnDateException.class)
    public ResponseEntity<String> handleSameReturnDate(SameReturnDateException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(RentalNotFoundException.class)
    public ResponseEntity<String> handleRentalNotFound(RentalNotFoundException exception) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(NotRentalReturnDateException.class)
    public ResponseEntity<String> handleNotRentalReturnDate(NotRentalReturnDateException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }
}

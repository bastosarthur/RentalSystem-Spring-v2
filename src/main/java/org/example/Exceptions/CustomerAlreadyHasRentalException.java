package org.example.Exceptions;

public class CustomerAlreadyHasRentalException extends RuntimeException {

    public CustomerAlreadyHasRentalException(String message) {
        super(message);
    }
}

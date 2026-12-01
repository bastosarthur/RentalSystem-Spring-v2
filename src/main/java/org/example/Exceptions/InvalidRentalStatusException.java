package org.example.Exceptions;

public class InvalidRentalStatusException extends RuntimeException {

    public InvalidRentalStatusException(String message) {
        super(message);
    }
}

package org.example.Exceptions;

public class RentalAlreadyCompletedException extends RuntimeException {

    public RentalAlreadyCompletedException(String message) {
        super(message);
    }
}

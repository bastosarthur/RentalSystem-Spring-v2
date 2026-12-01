package org.example.Exceptions;

public class RentalAlreadyCanceledException extends RuntimeException {

    public RentalAlreadyCanceledException(String message) {
        super(message);
    }
}

package org.example.Exceptions;

public class InvalidRentalDateException extends RuntimeException {

    public InvalidRentalDateException(String message) {
        super(message);
    }
}

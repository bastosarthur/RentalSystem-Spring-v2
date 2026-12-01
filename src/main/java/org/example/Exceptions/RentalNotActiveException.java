package org.example.Exceptions;

public class RentalNotActiveException extends RuntimeException {

    public RentalNotActiveException(String message) {
        super(message);
    }
}

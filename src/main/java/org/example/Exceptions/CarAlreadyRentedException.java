package org.example.Exceptions;

public class CarAlreadyRentedException extends RuntimeException {

    public CarAlreadyRentedException(String message) {
        super(message);
    }
}

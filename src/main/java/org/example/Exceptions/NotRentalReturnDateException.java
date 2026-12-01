package org.example.Exceptions;

public class NotRentalReturnDateException extends RuntimeException {

    public NotRentalReturnDateException(String message) {
        super(message);
    }
}

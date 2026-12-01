package org.example.Exceptions;

public class SamePhoneUpdateException extends RuntimeException {

    public SamePhoneUpdateException(String message) {
        super(message);
    }
}

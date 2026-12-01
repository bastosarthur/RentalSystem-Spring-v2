package org.example.Exceptions;

public class SameEmailUpdateException extends RuntimeException {

    public SameEmailUpdateException(String message) {
        super(message);
    }
}

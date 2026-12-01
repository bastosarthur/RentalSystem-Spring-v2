package org.example.Exceptions;

public class NullEmailException extends RuntimeException {

    public NullEmailException(String message) {
        super(message);
    }
}

package org.example.Exceptions;

public class PhoneAlreadyRegisteredException extends RuntimeException {

    public PhoneAlreadyRegisteredException(String message) {
        super(message);
    }
}

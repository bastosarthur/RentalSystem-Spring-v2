package org.example.Exceptions;

public class FeatureAlreadyRegisteredException extends RuntimeException{

    public FeatureAlreadyRegisteredException(String message) {
        super(message);
    }
}

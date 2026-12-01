package org.example.Exceptions;

public class FeatureNotFoundException extends RuntimeException{

    public FeatureNotFoundException(String message) {
        super(message);
    }
}

package com.nutrimatch.exception;

/**
 * Custom exception thrown when biometric input values (age, weight, height)
 * fall outside medically valid and safe boundaries.
 */
public class InvalidBiometricException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidBiometricException(String message) {
        super(message);
    }

    public InvalidBiometricException(String message, Throwable cause) {
        super(message, cause);
    }
}

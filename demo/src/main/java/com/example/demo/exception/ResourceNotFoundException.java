package com.example.demo.exception;

/**
 * Domain exception thrown when a requested entity (such as a Quiz or User)
 * cannot be located in the persistence store.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new exception with a descriptive error message.
     *
     * @param message human-readable explanation of the missing resource
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

package com.dixie.expense_tracker.exception;

public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(String message) {
        super(message) ; 
    }
    
}

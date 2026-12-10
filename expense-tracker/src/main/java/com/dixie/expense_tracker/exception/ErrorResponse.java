package com.dixie.expense_tracker.exception;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ErrorResponse {

    private LocalDateTime timestamp ; 

    private int status ; 

    private String error ; 

    private String message ; 

    private String path ; 

    private Map<String , String> validationErrors ; 
    
}

package com.dixie.expense_tracker.entity;

//Why use an enum?

// A role should only contain known values:

// USER
// ADMIN

// Without an enum, someone could accidentally save:

// "admn"
// "user123"
// "superhero"

// The enum prevents invalid role values in Java.

public enum Role {
    USER , 
    ADMIN
}

package com.example.demo.exception;

public class BlankOrNullParameterException extends RuntimeException {
    public BlankOrNullParameterException(String message) {
        super(message);
    }
}

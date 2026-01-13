package com.hackathon.zenith;

public class DatabaseConnectionTimeoutException extends RuntimeException {
    public DatabaseConnectionTimeoutException(String message) {
        super(message);
    }
}

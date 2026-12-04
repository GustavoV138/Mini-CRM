package com.gustavo.minicrm.exception;

public class DemoLimitExceededException extends RuntimeException {
    public DemoLimitExceededException(String message) {
        super(message);
    }
}

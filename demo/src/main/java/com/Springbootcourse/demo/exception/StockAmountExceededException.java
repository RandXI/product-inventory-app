package com.Springbootcourse.demo.exception;

public class StockAmountExceededException extends RuntimeException {
    public StockAmountExceededException(String message) {
        super("Stock amount exceeded: " + message);
    }
}

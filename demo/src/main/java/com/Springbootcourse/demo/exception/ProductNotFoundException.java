package com.Springbootcourse.demo.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String message) {
        super("Product not found: " + message);
    }
}

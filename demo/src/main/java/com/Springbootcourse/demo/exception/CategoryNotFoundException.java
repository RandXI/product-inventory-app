package com.Springbootcourse.demo.exception;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(String message) {
        super("Category not found: " + message);
    }
    
}

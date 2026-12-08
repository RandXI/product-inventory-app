package com.Springbootcourse.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice 
public class GlobalExceptionHandler {
    @ExceptionHandler(ProductNotFoundException.class)
public ResponseEntity<ExceptionResponse> handleProductNotFound(ProductNotFoundException ex) {
    ExceptionResponse response = new ExceptionResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage(), "Product not found");
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
}
@ExceptionHandler(CategoryNotFoundException.class)
public ResponseEntity<ExceptionResponse> handleCategoryNotFound(CategoryNotFoundException ex) {
    ExceptionResponse response = new ExceptionResponse(
        HttpStatus.NOT_FOUND.value(),
        ex.getMessage(),
        "Category not found"
    );

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
}
@ExceptionHandler(CategoryInUseException.class)
public ResponseEntity<ExceptionResponse> handleCategoryInUse(CategoryInUseException ex) {
    ExceptionResponse response = new ExceptionResponse(
        HttpStatus.CONFLICT.value(),
        ex.getMessage(),
        "Category in use"
    );

    return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
}
@ExceptionHandler(IllegalArgumentException.class)
public ResponseEntity<String> handleIllegalArgument(
        IllegalArgumentException ex) {
    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(ex.getMessage());
}
@ExceptionHandler(StockAmountExceededException.class)
public ResponseEntity<ExceptionResponse> handleStockAmountExceeded(StockAmountExceededException ex) {
    ExceptionResponse response = new ExceptionResponse(
        HttpStatus.CONFLICT.value(),
        ex.getMessage(),
        "Stock amount exceeded"
    );

    return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
}
}
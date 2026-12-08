package com.Springbootcourse.demo.exception;

public class ExceptionResponse {
    private Integer statusCode;
    private String message;
    private String error;
    public ExceptionResponse(Integer statusCode, String message, String error) {
    this.statusCode = statusCode;
    this.message = message;
    this.error = error;
}
    public Integer getStatusCode() {
        return statusCode;
    }
    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public String getError() {
        return error;
    }
    public void setError(String error) {
        this.error = error;
    }
}

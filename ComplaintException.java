package com.swms.exception;

/**
 * Custom exception for complaint-related errors.
 */
public class ComplaintException extends Exception {
    private final String errorCode;
    
    public ComplaintException(String message) {
        super(message);
        this.errorCode = "COMPLAINT-001";
    }
    
    public ComplaintException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "COMPLAINT-002";
    }
    
    public ComplaintException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public String getUserFriendlyMessage() {
        switch (errorCode) {
            case "COMPLAINT-001":
                return "An error occurred while processing your complaint. Please try again.";
            case "COMPLAINT-002":
                return "System error. Our team has been notified.";
            case "COMPLAINT-003":
                return "Invalid complaint data provided. Please check your inputs.";
            default:
                return "An unexpected error occurred. Please contact support.";
        }
    }
}
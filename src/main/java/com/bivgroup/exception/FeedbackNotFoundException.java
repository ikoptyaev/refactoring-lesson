package com.bivgroup.exception;

public class FeedbackNotFoundException extends RuntimeException {
    public FeedbackNotFoundException(Long id) { super("Feedback not found: " + id); }
}

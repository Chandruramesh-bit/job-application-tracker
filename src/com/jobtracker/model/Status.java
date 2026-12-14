package com.jobtracker.model;

public enum Status {
    APPLIED, INTERVIEW, OFFER, REJECTED;

    public static Status fromString(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Status cannot be empty.");
        }
        try {
            return Status.valueOf(input.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid status: " + input + ". Use APPLIED, INTERVIEW, OFFER or REJECTED.");
        }
    }
}
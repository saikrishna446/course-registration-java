package com.assessment.course.service;

/** Result of an enrollment or drop request. */
public record EnrollmentResult(Status status, String message) {
    public enum Status {
        ENROLLED,
        WAITLISTED,
        ALREADY_ENROLLED,
        ALREADY_WAITLISTED,
        INELIGIBLE,
        DROPPED,
        NOT_ENROLLED,
        INVALID_REQUEST
    }

    public static EnrollmentResult of(Status status, String message) {
        return new EnrollmentResult(status, message);
    }
}

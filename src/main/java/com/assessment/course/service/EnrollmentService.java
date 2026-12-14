package com.assessment.course.service;

import com.assessment.course.model.CourseOffering;
import com.assessment.course.model.Student;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * In-memory enrollment service for one course offering.
 * Synchronized state-changing methods serialize updates within this service instance.
 */
public final class EnrollmentService {
    private final CourseOffering course;
    private final Map<String, Student> enrolled = new LinkedHashMap<>();
    private final Map<String, Student> waitlist = new LinkedHashMap<>();

    public EnrollmentService(CourseOffering course) {
        this.course = Objects.requireNonNull(course, "Course offering is required");
    }

    public synchronized EnrollmentResult enrollStudent(Student student) {
        if (student == null) {
            return EnrollmentResult.of(EnrollmentResult.Status.INVALID_REQUEST,
                    "Student is required.");
        }

        String id = student.getStudentId();
        if (enrolled.containsKey(id)) {
            return EnrollmentResult.of(EnrollmentResult.Status.ALREADY_ENROLLED,
                    "Student is already enrolled.");
        }
        if (waitlist.containsKey(id)) {
            return EnrollmentResult.of(EnrollmentResult.Status.ALREADY_WAITLISTED,
                    "Student is already on the waitlist.");
        }
        if (!isEligible(student)) {
            return EnrollmentResult.of(EnrollmentResult.Status.INELIGIBLE,
                    "Student does not satisfy the course prerequisite.");
        }

        if (enrolled.size() < course.getCapacity()) {
            enrolled.put(id, student);
            return EnrollmentResult.of(EnrollmentResult.Status.ENROLLED,
                    "Enrollment successful.");
        }

        waitlist.put(id, student);
        return EnrollmentResult.of(EnrollmentResult.Status.WAITLISTED,
                "Course is full; student added to the waitlist.");
    }

    public synchronized EnrollmentResult dropStudent(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            return EnrollmentResult.of(EnrollmentResult.Status.INVALID_REQUEST,
                    "Student ID is required.");
        }

        Student removed = enrolled.remove(studentId);
        if (removed == null) {
            return EnrollmentResult.of(EnrollmentResult.Status.NOT_ENROLLED,
                    "Student is not currently enrolled.");
        }

        Optional<Student> promoted = promoteFromWaitlistInternal();
        String message = promoted
                .map(s -> "Student dropped. " + s.getStudentId() + " was promoted from the waitlist.")
                .orElse("Student dropped. No eligible waitlisted student was available.");
        return EnrollmentResult.of(EnrollmentResult.Status.DROPPED, message);
    }

    /**
     * Promotes the earliest currently eligible waitlisted student.
     * Ineligible students are skipped but retained in their original queue position.
     */
    public synchronized Optional<Student> promoteFromWaitlist() {
        if (enrolled.size() >= course.getCapacity()) {
            return Optional.empty();
        }
        return promoteFromWaitlistInternal();
    }

    private Optional<Student> promoteFromWaitlistInternal() {
        if (enrolled.size() >= course.getCapacity()) {
            return Optional.empty();
        }

        for (Map.Entry<String, Student> entry : waitlist.entrySet()) {
            Student candidate = entry.getValue();
            if (isEligible(candidate)) {
                String candidateId = entry.getKey();
                waitlist.remove(candidateId);
                enrolled.put(candidateId, candidate);
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    private boolean isEligible(Student student) {
        return student.hasCompletedPrerequisite(course.getRequiredPrerequisiteCode());
    }

    public synchronized List<Student> getEnrolledStudents() {
        return Collections.unmodifiableList(new ArrayList<>(enrolled.values()));
    }

    public synchronized List<Student> getWaitlistedStudents() {
        return Collections.unmodifiableList(new ArrayList<>(waitlist.values()));
    }

    public synchronized int getAvailableSeats() {
        return course.getCapacity() - enrolled.size();
    }

    public synchronized int getEnrollmentCount() {
        return enrolled.size();
    }

    public CourseOffering getCourse() {
        return course;
    }
}

package com.assessment.course.service;

import com.assessment.course.model.CourseOffering;
import com.assessment.course.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentServiceTest {
    private EnrollmentService service;

    @BeforeEach
    void setUp() {
        service = new EnrollmentService(
                new CourseOffering("JAVA-101", "Java Programming", 2, "JAVA-BASICS"));
    }

    private Student eligible(String id) {
        Student student = new Student(id, "Student " + id);
        student.completePrerequisite("JAVA-BASICS");
        return student;
    }

    @Test
    void enrollsWhenCapacityIsAvailable() {
        assertEquals(EnrollmentResult.Status.ENROLLED,
                service.enrollStudent(eligible("S1")).status());
        assertEquals(1, service.getEnrollmentCount());
        assertEquals(1, service.getAvailableSeats());
    }

    @Test
    void addsEligibleStudentToWaitlistWhenCourseIsFull() {
        service.enrollStudent(eligible("S1"));
        service.enrollStudent(eligible("S2"));

        assertEquals(EnrollmentResult.Status.WAITLISTED,
                service.enrollStudent(eligible("S3")).status());
        assertEquals(List.of("S3"), service.getWaitlistedStudents().stream()
                .map(Student::getStudentId).toList());
    }

    @Test
    void preventsDuplicateEnrollmentAndWaitlistRequests() {
        Student first = eligible("S1");
        service.enrollStudent(first);
        assertEquals(EnrollmentResult.Status.ALREADY_ENROLLED,
                service.enrollStudent(first).status());

        service.enrollStudent(eligible("S2"));
        Student waiting = eligible("S3");
        service.enrollStudent(waiting);
        assertEquals(EnrollmentResult.Status.ALREADY_WAITLISTED,
                service.enrollStudent(waiting).status());

        assertEquals(1, service.getWaitlistedStudents().size());
    }

    @Test
    void droppingStudentPromotesEarliestEligibleWaitlistedStudent() {
        service.enrollStudent(eligible("S1"));
        service.enrollStudent(eligible("S2"));
        service.enrollStudent(eligible("S3"));
        service.enrollStudent(eligible("S4"));

        assertEquals(EnrollmentResult.Status.DROPPED, service.dropStudent("S1").status());

        assertTrue(service.getEnrolledStudents().stream()
                .anyMatch(student -> student.getStudentId().equals("S3")));
        assertEquals(List.of("S4"), service.getWaitlistedStudents().stream()
                .map(Student::getStudentId).toList());
        assertEquals(2, service.getEnrollmentCount());
    }

    @Test
    void rejectsStudentWhoDoesNotMeetPrerequisite() {
        Student ineligible = new Student("S9", "Ineligible Student");

        assertEquals(EnrollmentResult.Status.INELIGIBLE,
                service.enrollStudent(ineligible).status());
        assertEquals(0, service.getEnrollmentCount());
        assertTrue(service.getWaitlistedStudents().isEmpty());
    }

    @Test
    void skipsButRetainsIneligibleWaitlistedStudent() {
        service.enrollStudent(eligible("S1"));
        service.enrollStudent(eligible("S2"));

        Student firstInQueue = eligible("S3");
        Student secondInQueue = eligible("S4");
        service.enrollStudent(firstInQueue);
        service.enrollStudent(secondInQueue);

        // Eligibility is checked again when a seat opens.
        firstInQueue.removeCompletedPrerequisite("JAVA-BASICS");

        assertEquals(EnrollmentResult.Status.DROPPED, service.dropStudent("S1").status());

        // S3 is skipped but retained; S4 is the earliest eligible learner.
        assertTrue(service.getEnrolledStudents().stream()
                .anyMatch(student -> student.getStudentId().equals("S4")));
        assertEquals(List.of("S3"), service.getWaitlistedStudents().stream()
                .map(Student::getStudentId).toList());

        // If S3 becomes eligible again, a later drop opens another seat and
        // promotion can select them.
        firstInQueue.completePrerequisite("JAVA-BASICS");
        assertEquals(EnrollmentResult.Status.DROPPED,
                service.dropStudent("S2").status());
        assertTrue(service.getEnrolledStudents().stream()
                .anyMatch(student -> student.getStudentId().equals("S3")));
        assertTrue(service.getWaitlistedStudents().isEmpty());
    }

    @Test
    void invalidAndRepeatedDropsDoNotCorruptState() {
        service.enrollStudent(eligible("S1"));

        assertEquals(EnrollmentResult.Status.INVALID_REQUEST,
                service.dropStudent(" ").status());
        assertEquals(EnrollmentResult.Status.DROPPED,
                service.dropStudent("S1").status());
        assertEquals(EnrollmentResult.Status.NOT_ENROLLED,
                service.dropStudent("S1").status());
        assertEquals(0, service.getEnrollmentCount());
        assertEquals(2, service.getAvailableSeats());
    }

    @Test
    void rejectsInvalidCourseCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> new CourseOffering("C1", "Invalid", 0, null));
    }
}

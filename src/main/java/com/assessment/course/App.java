package com.assessment.course;

import com.assessment.course.model.CourseOffering;
import com.assessment.course.model.Student;
import com.assessment.course.service.EnrollmentService;

/** Small command-line demonstration of the service workflow. */
public final class App {
    private App() { }

    public static void main(String[] args) {
        CourseOffering course = new CourseOffering("JAVA-101", "Java Programming", 2, "JAVA-BASICS");
        EnrollmentService service = new EnrollmentService(course);

        Student alice = eligibleStudent("S001", "Alice");
        Student bob = eligibleStudent("S002", "Bob");
        Student charlie = eligibleStudent("S003", "Charlie");

        System.out.println(service.enrollStudent(alice).message());
        System.out.println(service.enrollStudent(bob).message());
        System.out.println(service.enrollStudent(charlie).message());

        System.out.println(service.dropStudent("S001").message());
        System.out.println("Enrolled: " + service.getEnrolledStudents().stream()
                .map(Student::getStudentName).toList());
        System.out.println("Waitlist: " + service.getWaitlistedStudents().stream()
                .map(Student::getStudentName).toList());
    }

    private static Student eligibleStudent(String id, String name) {
        Student student = new Student(id, name);
        student.completePrerequisite("JAVA-BASICS");
        return student;
    }
}

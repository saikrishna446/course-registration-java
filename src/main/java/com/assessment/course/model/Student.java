package com.assessment.course.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A learner. Completed prerequisite codes may change over time.
 */
public final class Student {
    private final String studentId;
    private final String studentName;
    private final Set<String> completedPrerequisites = new HashSet<>();

    public Student(String studentId, String studentName) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID cannot be empty");
        }
        if (studentName == null || studentName.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be empty");
        }
        this.studentId = studentId;
        this.studentName = studentName;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public synchronized void completePrerequisite(String prerequisiteCode) {
        if (prerequisiteCode == null || prerequisiteCode.isBlank()) {
            throw new IllegalArgumentException("Prerequisite code cannot be empty");
        }
        completedPrerequisites.add(prerequisiteCode);
    }

    public synchronized void removeCompletedPrerequisite(String prerequisiteCode) {
        if (prerequisiteCode != null) {
            completedPrerequisites.remove(prerequisiteCode);
        }
    }

    public synchronized boolean hasCompletedPrerequisite(String prerequisiteCode) {
        return prerequisiteCode == null || completedPrerequisites.contains(prerequisiteCode);
    }

    public synchronized Set<String> getCompletedPrerequisites() {
        return Collections.unmodifiableSet(new HashSet<>(completedPrerequisites));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Student student)) return false;
        return studentId.equals(student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }
}

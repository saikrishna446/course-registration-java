package com.assessment.course.model;

/** Immutable configuration for one course offering. */
public final class CourseOffering {
    private final String courseId;
    private final String courseName;
    private final int capacity;
    private final String requiredPrerequisiteCode;

    public CourseOffering(String courseId, String courseName, int capacity,
                          String requiredPrerequisiteCode) {
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("Course ID cannot be empty");
        }
        if (courseName == null || courseName.isBlank()) {
            throw new IllegalArgumentException("Course name cannot be empty");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Course capacity must be greater than zero");
        }
        if (requiredPrerequisiteCode != null && requiredPrerequisiteCode.isBlank()) {
            throw new IllegalArgumentException("Prerequisite code cannot be blank; use null for no prerequisite");
        }
        this.courseId = courseId;
        this.courseName = courseName;
        this.capacity = capacity;
        this.requiredPrerequisiteCode = requiredPrerequisiteCode;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getRequiredPrerequisiteCode() {
        return requiredPrerequisiteCode;
    }
}

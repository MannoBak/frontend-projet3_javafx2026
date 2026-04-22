package com.example.front.dto;

public class EnrollmentRequestDto {
    private Long studentId;
    private Long courseId;

    public EnrollmentRequestDto() {}

    public EnrollmentRequestDto(Long studentId, Long courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
}
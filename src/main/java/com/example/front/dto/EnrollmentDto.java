package com.example.front.dto;

public class EnrollmentDto {
    private Long id;
    private StudentDto student;
    private CourseDto course;

    public EnrollmentDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public StudentDto getStudent() { return student; }
    public void setStudent(StudentDto student) { this.student = student; }

    public CourseDto getCourse() { return course; }
    public void setCourse(CourseDto course) { this.course = course; }

    // Helpers affichage TableView
    public String getStudentName() {
        return student == null ? "" : student.getFirstName() + " " + student.getLastName();
    }

    public String getCourseTitle() {
        return course == null ? "" : course.getTitle();
    }
}
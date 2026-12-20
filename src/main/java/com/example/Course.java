package com.example;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String courseName;
    private int courseCode;
    private int creditPoints;

    // Owning side: the 'courses' table holds the lecturer_id column.
    @ManyToOne
    @JoinColumn(name = "lecturer_id")
    private Lecturer lecturer;

    // Inverse side: the column course_id lives in 'lessons' (Lesson.course). No column here.
    @OneToMany(mappedBy = "course")
    @OrderBy("dateTime")
    private List<Lesson> lessons = new ArrayList<>();

    protected Course() {
    }   // for Hibernate

    public Course(String courseName, int courseCode, int creditPoints, Lecturer lecturer) {
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.creditPoints = creditPoints;
        this.lecturer = lecturer;

    }

    public int getId() {
        return id;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getCourseCode() {
        return courseCode;
    }

    public int getCreditPoints() {
        return creditPoints;
    }

    public Lecturer getLecturer() {
        return lecturer;
    }

    public List<Lesson> getLessons() {
        return lessons;
    }
}

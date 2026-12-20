package com.example;

import javax.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "lessons")
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // DATETIME is a MySQL keyword, so the column gets another name.
    @Column(name = "lesson_date_time")
    private LocalDateTime dateTime;
    private int length;
    private String location;

    // Owning side: the 'lessons' table holds the course_id column.
    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;

    protected Lesson() {
    }   // for Hibernate

    public Lesson(LocalDateTime dateTime, int length, String location, Course course) {
        this.dateTime = dateTime;
        this.length = length;
        this.location = location;
        this.course = course;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public int getLength() {
        return length;
    }

    public String getLocation() {
        return location;
    }

    public Course getCourse() {
        return course;
    }
}

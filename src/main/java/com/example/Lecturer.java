package com.example;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lecturers")
public class Lecturer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String firstName;
    private String lastName;
    private String expertise;
    private String email;

    // Inverse side: the column lives in 'courses' (Course.lecturer). No column here.
    @OneToMany(mappedBy = "lecturer")
    private List<Course> courses = new ArrayList<>();

    protected Lecturer() {
    }   // for Hibernate

    public Lecturer(String firstName, String lastName, String expertise, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.expertise = expertise;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getExpertise() {
        return expertise;
    }

    public String getEmail() {
        return email;
    }

    public List<Course> getCourses() {
        return courses;
    }
}

package com.example;

import javax.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // NUMBER is a MySQL keyword, so the column gets another name.
    @Column(name = "student_number")
    private int number;
    private String firstName;
    private String lastName;
    private String email;

    // Owning side of the many-to-many: this class declares the link table student_course.
    // A Set (not a List) makes Hibernate use (student_id, course_id) as the primary key
    // of student_course, so the same student cannot be enrolled in the same course twice.
    @ManyToMany
    @JoinTable(name = "student_course",
            joinColumns = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id"))
    @OrderBy("courseName")
    private Set<Course> courses = new HashSet<>();

    protected Student() {
    }   // for Hibernate

    public Student(int number, String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.number = number;
        this.email = email;
    }

    public void enroll(Course c) {
        courses.add(c);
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

    public int getNumber() {
        return number;
    }

    public String getEmail() {
        return email;
    }

    public Set<Course> getCourses() {
        return courses;
    }
}
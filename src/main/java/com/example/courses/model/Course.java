package com.example.courses.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private int hours;
    private int price;

    @ManyToOne
    @JoinColumn(name = "instructor_id")
    private Instructor instructor;

    protected Course() {
    }

    public Course(String title, int hours, int price, Instructor instructor) {
        this.title = title;
        this.hours = hours;
        this.price = price;
        this.instructor = instructor;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public int getHours() { return hours; }
    public int getPrice() { return price; }
    public Instructor getInstructor() { return instructor; }

    public void setTitle(String title) { this.title = title; }
    public void setHours(int hours) { this.hours = hours; }
    public void setPrice(int price) { this.price = price; }
    public void setInstructor(Instructor instructor) { this.instructor = instructor; }
}

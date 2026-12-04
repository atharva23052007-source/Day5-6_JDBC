package com.day6practice;
public class Student {
    private final String name, email, course;
    private final int age;
    private final double marks;
    public Student(String name, String email, int age, String course, double marks) {
        this.name = name; this.email = email; this.age = age;
        this.course = course; this.marks = marks;
    }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getAge() { return age; }
    public String getCourse() { return course; }
    public double getMarks() { return marks; }
}

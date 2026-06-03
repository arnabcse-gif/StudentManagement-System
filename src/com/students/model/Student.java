package com.students.model;

import java.io.Serializable;

public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private int age;
    private String email;
    private String course;
    private double gpa;

    public Student(String id, String name, int age, String email, String course, double gpa) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.email = email;
        this.course = course;
        this.gpa = gpa;
    }

    public String getId()     { return id; }
    public String getName()   { return name; }
    public int getAge()       { return age; }
    public String getEmail()  { return email; }
    public String getCourse() { return course; }
    public double getGpa()    { return gpa; }

    public void setName(String name)     { this.name = name; }
    public void setAge(int age)          { this.age = age; }
    public void setEmail(String email)   { this.email = email; }
    public void setCourse(String course) { this.course = course; }
    public void setGpa(double gpa)       { this.gpa = gpa; }

    public String toCsv() {
        return String.join(",", id, name, String.valueOf(age), email, course, String.valueOf(gpa));
    }

    public static Student fromCsv(String line) {
        String[] p = line.split(",", 6);
        if (p.length != 6) throw new IllegalArgumentException("Bad line: " + line);
        return new Student(p[0].trim(), p[1].trim(),
            Integer.parseInt(p[2].trim()), p[3].trim(), p[4].trim(),
            Double.parseDouble(p[5].trim()));
    }

    @Override
    public String toString() {
        return String.format(
            "  ID     : %s%n  Name   : %s%n  Age    : %d%n  Email  : %s%n  Course : %s%n  GPA    : %.2f",
            id, name, age, email, course, gpa);
    }
}

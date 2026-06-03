package com.students.util;

public class Validator {
    private Validator() {}

    public static boolean isValidId(String id) {
        return id != null && id.matches("[A-Za-z0-9\\-_]{2,15}");
    }
    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() && name.length() <= 60;
    }
    public static boolean isValidAge(int age) { return age >= 10 && age <= 100; }
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");
    }
    public static boolean isValidCourse(String course) {
        return course != null && !course.trim().isEmpty();
    }
    public static boolean isValidGpa(double gpa) { return gpa >= 0.0 && gpa <= 10.0; }

    public static int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return -1; }
    }
    public static double parseDouble(String s) {
        try { return Double.parseDouble(s.trim()); } catch (NumberFormatException e) { return -1; }
    }
}

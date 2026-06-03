package com.students.ui;

import com.students.model.Student;
import com.students.service.StudentService;
import com.students.util.Validator;
import java.util.*;

public class ConsoleUI {

    private static final String LINE = "============================================";
    private static final String THIN = "--------------------------------------------";

    private final StudentService service;
    private final Scanner sc;

    public ConsoleUI(StudentService service) {
        this.service = service;
        this.sc = new Scanner(System.in);
    }

    public void start() {
        System.out.println();
        System.out.println("  " + LINE);
        System.out.println("      STUDENT RECORD SYSTEM  v1.0");
        System.out.println("  " + LINE);
        System.out.println("  Data file: " + service.getFilePath());
        System.out.println();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Enter choice").trim();
            System.out.println();
            switch (choice) {
                case "1": addStudent();      break;
                case "2": viewAll();         break;
                case "3": search();          break;
                case "4": updateStudent();   break;
                case "5": deleteStudent();   break;
                case "6": showStats();       break;
                case "0": running = false;   break;
                default:  System.out.println("  Invalid option. Enter 0-6.\n");
            }
        }
        System.out.println("\n  Goodbye! Data saved to: " + service.getFilePath());
        sc.close();
    }

    private void printMenu() {
        System.out.println("  " + THIN);
        System.out.println("  MAIN MENU");
        System.out.println("  " + THIN);
        System.out.println("   1. Add Student");
        System.out.println("   2. View All Students");
        System.out.println("   3. Search / Filter");
        System.out.println("   4. Update Student");
        System.out.println("   5. Delete Student");
        System.out.println("   6. Statistics");
        System.out.println("   0. Exit");
        System.out.println("  " + THIN);
    }

    private void addStudent() {
        System.out.println("  -- Add New Student --\n");

        String id = promptValidated("Student ID (e.g. S001)",
            v -> Validator.isValidId(v) ? null : "ID must be 2-15 alphanumeric chars.");

        String name = promptValidated("Full Name",
            v -> Validator.isValidName(v) ? null : "Name cannot be empty.");

        int age = promptInt("Age",
            v -> Validator.isValidAge(v) ? null : "Age must be 10-100.");

        String email = promptValidated("Email",
            v -> Validator.isValidEmail(v) ? null : "Enter a valid email.");

        String course = promptValidated("Course",
            v -> Validator.isValidCourse(v) ? null : "Course cannot be empty.");

        double gpa = promptDouble("GPA (0.0 - 10.0)",
            v -> Validator.isValidGpa(v) ? null : "GPA must be 0.0 to 10.0.");

        if (service.addStudent(new Student(id, name, age, email, course, gpa))) {
            System.out.println("\n  Student added successfully!\n");
        }
    }

    private void viewAll() {
        System.out.println("  -- All Students --\n");
        List<Student> all = service.getAllStudents();
        if (all.isEmpty()) { System.out.println("  No students on record.\n"); return; }
        printTable(all);
        System.out.printf("%n  Total: %d student(s)%n%n", all.size());
    }

    private void search() {
        System.out.println("  -- Search --\n");
        System.out.println("   1. Search by ID");
        System.out.println("   2. Search by Name");
        System.out.println("   3. Filter by Course\n");
        String c = prompt("Choose").trim();
        switch (c) {
            case "1": {
                String id = prompt("Student ID");
                service.findById(id).ifPresentOrElse(
                    s -> { System.out.println("\n" + s + "\n"); },
                    () -> System.out.println("\n  Not found: " + id + "\n"));
                break;
            }
            case "2": {
                List<Student> r = service.searchByName(prompt("Name (partial)"));
                if (r.isEmpty()) System.out.println("\n  No matches.\n");
                else { System.out.println(); printTable(r); System.out.println(); }
                break;
            }
            case "3": {
                String course = prompt("Course name");
                List<Student> r = service.filterByCourse(course);
                if (r.isEmpty()) System.out.println("\n  No students in '" + course + "'.\n");
                else { System.out.println(); printTable(r); System.out.println(); }
                break;
            }
            default: System.out.println("  Invalid.\n");
        }
    }

    private void updateStudent() {
        System.out.println("  -- Update Student --\n");
        String id = prompt("Student ID to update");
        Optional<Student> opt = service.findById(id);
        if (opt.isEmpty()) { System.out.println("  Not found: " + id + "\n"); return; }
        Student s = opt.get();
        System.out.println("\n  Current record:\n" + s);
        System.out.println("\n  Press Enter to keep current value.\n");

        String name   = promptOrKeep("Name",   s.getName());
        int    age    = promptIntOrKeep("Age",  s.getAge());
        String email  = promptOrKeep("Email",  s.getEmail());
        String course = promptOrKeep("Course", s.getCourse());
        double gpa    = promptDoubleOrKeep("GPA", s.getGpa());

        if (service.updateStudent(id, name, age, email, course, gpa))
            System.out.println("\n  Updated successfully!\n");
    }

    private void deleteStudent() {
        System.out.println("  -- Delete Student --\n");
        String id = prompt("Student ID to delete");
        Optional<Student> opt = service.findById(id);
        if (opt.isEmpty()) { System.out.println("  Not found: " + id + "\n"); return; }
        System.out.println("\n" + opt.get());
        String confirm = prompt("\n  Confirm delete? (yes/no)");
        if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
            if (service.deleteStudent(id)) System.out.println("  Deleted.\n");
        } else {
            System.out.println("  Cancelled.\n");
        }
    }

    private void showStats() {
        System.out.println("  -- Statistics --\n");
        System.out.printf("  Total students : %d%n", service.getTotalCount());
        service.getAverageGpa().ifPresent(avg -> System.out.printf("  Average GPA    : %.2f%n", avg));

        Map<String, Long> byCourse = service.getCountByCourse();
        if (!byCourse.isEmpty()) {
            System.out.println("\n  Students by course:");
            byCourse.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> System.out.printf("    %-30s %d%n", e.getKey(), e.getValue()));
        }

        List<Student> top = service.getTopStudents(3);
        if (!top.isEmpty()) {
            System.out.println("\n  Top 3 by GPA:");
            for (int i = 0; i < top.size(); i++)
                System.out.printf("    %d. %-25s %.2f%n", i+1, top.get(i).getName(), top.get(i).getGpa());
        }
        System.out.println();
    }

    private void printTable(List<Student> list) {
        String fmt = "  %-10s %-20s %-5s %-25s %-20s %s%n";
        System.out.printf(fmt, "ID", "Name", "Age", "Email", "Course", "GPA");
        System.out.println("  " + THIN + THIN);
        list.forEach(s -> System.out.printf(fmt,
            s.getId(), s.getName(), s.getAge(), s.getEmail(), s.getCourse(),
            String.format("%.2f", s.getGpa())));
    }

    private String prompt(String label) {
        System.out.print("  " + label + ": ");
        return sc.nextLine();
    }

    private String promptValidated(String label, java.util.function.Function<String, String> v) {
        while (true) {
            String input = prompt(label).trim();
            String err = v.apply(input);
            if (err == null) return input;
            System.out.println("  ERROR: " + err);
        }
    }

    private int promptInt(String label, java.util.function.Function<Integer, String> v) {
        while (true) {
            int val = Validator.parseInt(prompt(label).trim());
            if (val == -1) { System.out.println("  ERROR: Enter a valid integer."); continue; }
            String err = v.apply(val);
            if (err == null) return val;
            System.out.println("  ERROR: " + err);
        }
    }

    private double promptDouble(String label, java.util.function.Function<Double, String> v) {
        while (true) {
            double val = Validator.parseDouble(prompt(label).trim());
            if (val < 0) { System.out.println("  ERROR: Enter a valid number."); continue; }
            String err = v.apply(val);
            if (err == null) return val;
            System.out.println("  ERROR: " + err);
        }
    }

    private String promptOrKeep(String label, String current) {
        System.out.print("  " + label + " [" + current + "]: ");
        String input = sc.nextLine().trim();
        return input.isEmpty() ? current : input;
    }

    private int promptIntOrKeep(String label, int current) {
        System.out.print("  " + label + " [" + current + "]: ");
        String input = sc.nextLine().trim();
        if (input.isEmpty()) return current;
        int val = Validator.parseInt(input);
        return val == -1 ? current : val;
    }

    private double promptDoubleOrKeep(String label, double current) {
        System.out.printf("  %s [%.2f]: ", label, current);
        String input = sc.nextLine().trim();
        if (input.isEmpty()) return current;
        double val = Validator.parseDouble(input);
        return val < 0 ? current : val;
    }
}

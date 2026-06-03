package com.students.service;

import com.students.model.Student;
import com.students.storage.FileStorage;
import java.util.*;
import java.util.stream.*;

public class StudentService {
    private final FileStorage storage;
    private final List<Student> students;

    public StudentService(FileStorage storage) {
        this.storage = storage;
        this.students = new ArrayList<>(storage.loadAll());
    }

    public boolean addStudent(Student s) {
        if (findById(s.getId()).isPresent()) {
            System.out.println("  ERROR: ID '" + s.getId() + "' already exists.");
            return false;
        }
        students.add(s);
        return storage.saveAll(students);
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public Optional<Student> findById(String id) {
        return students.stream().filter(s -> s.getId().equalsIgnoreCase(id)).findFirst();
    }

    public List<Student> searchByName(String query) {
        String q = query.toLowerCase();
        return students.stream().filter(s -> s.getName().toLowerCase().contains(q)).collect(Collectors.toList());
    }

    public List<Student> filterByCourse(String course) {
        return students.stream().filter(s -> s.getCourse().equalsIgnoreCase(course)).collect(Collectors.toList());
    }

    public List<Student> getTopStudents(int n) {
        return students.stream()
            .sorted(Comparator.comparingDouble(Student::getGpa).reversed())
            .limit(n).collect(Collectors.toList());
    }

    public boolean updateStudent(String id, String name, int age, String email, String course, double gpa) {
        Optional<Student> opt = findById(id);
        if (opt.isEmpty()) { System.out.println("  ERROR: ID '" + id + "' not found."); return false; }
        Student s = opt.get();
        s.setName(name); s.setAge(age); s.setEmail(email); s.setCourse(course); s.setGpa(gpa);
        return storage.saveAll(students);
    }

    public boolean deleteStudent(String id) {
        boolean removed = students.removeIf(s -> s.getId().equalsIgnoreCase(id));
        if (!removed) { System.out.println("  ERROR: ID '" + id + "' not found."); return false; }
        return storage.saveAll(students);
    }

    public int getTotalCount() { return students.size(); }

    public OptionalDouble getAverageGpa() {
        return students.stream().mapToDouble(Student::getGpa).average();
    }

    public Map<String, Long> getCountByCourse() {
        return students.stream().collect(Collectors.groupingBy(Student::getCourse, Collectors.counting()));
    }

    public String getFilePath() { return storage.getFilePath(); }
}

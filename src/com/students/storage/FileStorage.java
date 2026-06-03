package com.students.storage;

import com.students.model.Student;
import java.io.*;
import java.util.*;

public class FileStorage {
    private final String filePath;

    public FileStorage(String filePath) {
        this.filePath = filePath;
        ensureFileExists();
    }

    public List<Student> loadAll() {
        List<Student> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    try { list.add(Student.fromCsv(line)); }
                    catch (Exception e) { System.err.println("Skipping bad line: " + line); }
                }
            }
        } catch (IOException e) {
            System.err.println("Cannot read file: " + e.getMessage());
        }
        return list;
    }

    public boolean saveAll(List<Student> students) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            bw.write("# Student Record System - Data File");
            bw.newLine();
            for (Student s : students) {
                bw.write(s.toCsv());
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Cannot write file: " + e.getMessage());
            return false;
        }
    }

    public String getFilePath() { return filePath; }

    private void ensureFileExists() {
        try {
            File f = new File(filePath);
            if (f.getParentFile() != null) f.getParentFile().mkdirs();
            if (!f.exists()) {
                f.createNewFile();
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
                    bw.write("# Student Record System - Data File");
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Cannot create data file: " + e.getMessage());
        }
    }
}

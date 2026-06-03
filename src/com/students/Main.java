package com.students;

import com.students.service.StudentService;
import com.students.storage.FileStorage;
import com.students.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        String filePath = args.length > 0 ? args[0] : "data/students.csv";
        FileStorage storage = new FileStorage(filePath);
        StudentService service = new StudentService(storage);
        ConsoleUI ui = new ConsoleUI(service);
        ui.start();
    }
}

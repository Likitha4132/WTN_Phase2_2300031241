
package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Student;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final List<Student> students = new ArrayList<>();

    public StudentController() {
        students.add(new Student(
                101, "Manasa", "ECE",
                "manasa@example.com", 95));

        students.add(new Student(
                102, "Priya", "CSE",
                "priya@example.com", 88));
    }

    // GET - Retrieve all students
    @GetMapping
    public List<Student> getAllStudents() {
        return students;
    }

    // GET - Retrieve student by ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(
            @PathVariable int id) {

        for (Student student : students) {
            if (student.getStudentId() == id) {
                return ResponseEntity.ok(student);
            }
        }

        return ResponseEntity.notFound().build();
    }

    // POST - Add a new student
    @PostMapping
    public ResponseEntity<?> addStudent(
            @RequestBody Student student) {

        for (Student existing : students) {
            if (existing.getStudentId() ==
                    student.getStudentId()) {
                return ResponseEntity.status(409)
                        .body("Student ID already exists");
            }
        }

        students.add(student);

        return ResponseEntity.status(201).body(student);
    }

    // PUT - Update an existing student
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable int id,
            @RequestBody Student updatedStudent) {

        for (Student student : students) {
            if (student.getStudentId() == id) {

                student.setStudentName(
                        updatedStudent.getStudentName());

                student.setDepartment(
                        updatedStudent.getDepartment());

                student.setEmail(
                        updatedStudent.getEmail());

                student.setMarks(
                        updatedStudent.getMarks());

                return ResponseEntity.ok(student);
            }
        }

        return ResponseEntity.notFound().build();
    }

    // DELETE - Delete a student
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStudent(
            @PathVariable int id) {

        boolean removed = students.removeIf(
                student -> student.getStudentId() == id);

        if (removed) {
            return ResponseEntity.ok(
                    "Student deleted successfully");
        }

        return ResponseEntity.status(404)
                .body("Student not found");
    }
}

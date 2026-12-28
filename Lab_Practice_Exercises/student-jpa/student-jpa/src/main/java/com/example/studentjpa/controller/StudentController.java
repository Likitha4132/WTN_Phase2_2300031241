package com.example.studentjpa.controller;

import com.example.studentjpa.model.Student;
import com.example.studentjpa.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    // Save a student
    @PostMapping
    public ResponseEntity<Student> saveStudent(
            @RequestBody Student student) {

        Student savedStudent = repository.save(student);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedStudent);
    }

    // Retrieve all students
    @GetMapping
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    // Retrieve student by ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(
            @PathVariable int id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update an existing student
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable int id,
            @RequestBody Student student) {

        return repository.findById(id).map(existing -> {

            existing.setStudentName(student.getStudentName());
            existing.setDepartment(student.getDepartment());
            existing.setEmail(student.getEmail());
            existing.setMarks(student.getMarks());

            return ResponseEntity.ok(repository.save(existing));

        }).orElse(ResponseEntity.notFound().build());
    }

    // Delete a student
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStudent(
            @PathVariable int id) {

        if (repository.existsById(id)) {

            repository.deleteById(id);

            return ResponseEntity.ok(
                    "Student deleted successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Student not found");
    }
    @GetMapping("/department/{department}")
    public List<Student> getByDepartment(
            @PathVariable String department) {
        return repository.findByDepartment(department);
    }

    @GetMapping("/name/{studentName}")
    public List<Student> getByStudentName(
            @PathVariable String studentName) {
        return repository.findByStudentName(studentName);
    }

    @GetMapping("/marks/{marks}")
    public List<Student> getByMarksGreaterThan(
            @PathVariable double marks) {
        return repository.findByMarksGreaterThan(marks);
    }
}
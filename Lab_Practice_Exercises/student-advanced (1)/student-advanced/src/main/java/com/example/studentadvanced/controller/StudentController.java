package com.example.studentadvanced.controller;

import com.example.studentadvanced.model.Student;
import com.example.studentadvanced.repository.StudentRepository;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    // Add student
    @PostMapping
    public Student addStudent(@RequestBody Student student) {
        return repository.save(student);
    }

    // Display all students
    @GetMapping
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    // Pagination
    @GetMapping("/page")
    public Page<Student> getStudentsByPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size) {

        return repository.findAll(
                PageRequest.of(page, size, Sort.by("studentId")));
    }

    // Sort students by name
    @GetMapping("/sort/name")
    public List<Student> sortByName() {
        return repository.findAll(
                Sort.by(Sort.Direction.ASC, "studentName"));
    }

    // Sort students by marks
    @GetMapping("/sort/marks")
    public List<Student> sortByMarks() {
        return repository.findAll(
                Sort.by(Sort.Direction.DESC, "marks"));
    }

    // Filter students by department
    @GetMapping("/department/{department}")
    public Page<Student> getByDepartment(
            @PathVariable String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size) {

        return repository.findByDepartment(
                department, PageRequest.of(page, size,
                        Sort.by("studentId")));
    }
    @PostMapping("/bulk")
    public List<Student> addStudents(@RequestBody List<Student> students) {
        return repository.saveAll(students);
    }
}
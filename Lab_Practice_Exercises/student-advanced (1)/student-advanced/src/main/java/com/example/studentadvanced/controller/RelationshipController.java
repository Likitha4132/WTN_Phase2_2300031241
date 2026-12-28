package com.example.studentadvanced.controller;

import com.example.studentadvanced.model.*;
import com.example.studentadvanced.repository.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/relationships")
@Transactional
public class RelationshipController {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public RelationshipController(
            StudentRepository studentRepository,
            DepartmentRepository departmentRepository,
            CourseRepository courseRepository) {

        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    // Create department
    @PostMapping("/departments")
    public Department addDepartment(
            @RequestBody Department department) {
        return departmentRepository.save(department);
    }

    // Create course
    @PostMapping("/courses")
    public Course addCourse(@RequestBody Course course) {
        return courseRepository.save(course);
    }

    // One-to-One: Assign address to student
    @PutMapping("/students/{studentId}/address")
    public Student assignAddress(
            @PathVariable int studentId,
            @RequestBody Address address) {

        Student student = findStudent(studentId);
        student.setAddress(address);

        return studentRepository.save(student);
    }

    // One-to-Many: Assign student to department
    @PutMapping("/students/{studentId}/department/{departmentId}")
    public Student assignDepartment(
            @PathVariable int studentId,
            @PathVariable Long departmentId) {

        Student student = findStudent(studentId);

        Department department = departmentRepository
                .findById(departmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found"));

        student.setDepartmentEntity(department);
        student.setDepartment(department.getDepartmentName());

        return studentRepository.save(student);
    }

    // Many-to-Many: Enroll student in course
    @PutMapping("/students/{studentId}/courses/{courseId}")
    public Student assignCourse(
            @PathVariable int studentId,
            @PathVariable Long courseId) {

        Student student = findStudent(studentId);

        Course course = courseRepository
                .findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Course not found"));

        if (!student.getCourses().contains(course)) {
            student.getCourses().add(course);
        }

        return studentRepository.save(student);
    }

    // Display departments
    @GetMapping("/departments")
    public List<Department> getDepartments() {
        return departmentRepository.findAll();
    }

    // Display courses
    @GetMapping("/courses")
    public List<Course> getCourses() {
        return courseRepository.findAll();
    }

    // Display students belonging to a department
    @GetMapping("/departments/{departmentId}/students")
    public List<Student> getDepartmentStudents(
            @PathVariable Long departmentId) {

        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found"))
                .getStudents();
    }

    // Display students enrolled in a course
    @GetMapping("/courses/{courseId}/students")
    public List<Student> getCourseStudents(
            @PathVariable Long courseId) {

        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Course not found"))
                .getStudents();
    }

    private Student findStudent(int studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found"));
    }
}
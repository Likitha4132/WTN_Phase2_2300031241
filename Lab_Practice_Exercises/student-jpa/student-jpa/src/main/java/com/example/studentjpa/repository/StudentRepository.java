package com.example.studentjpa.repository;

import com.example.studentjpa.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository
        extends JpaRepository<Student, Integer> {

    List<Student> findByDepartment(String department);

    List<Student> findByStudentName(String studentName);

    List<Student> findByMarksGreaterThan(double marks);

}
package com.example.studentadvanced.repository;

import com.example.studentadvanced.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    Page<Student> findByDepartment(String department, Pageable pageable);

}
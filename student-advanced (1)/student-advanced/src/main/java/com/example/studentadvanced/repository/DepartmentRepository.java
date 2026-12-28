package com.example.studentadvanced.repository;

import com.example.studentadvanced.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

}
package com.example.studentadvanced.repository;

import com.example.studentadvanced.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

}
package com.wtn.lab;
import org.springframework.data.jpa.repository.*;
 import org.springframework.data.repository.query.Param;
 import java.util.*;
 public interface StudentRepository extends JpaRepository<Student,Long> {
 List<Student> findByDepartment(String department);
 List<Student> findByStudentName(String studentName);
 List<Student> findByMarksGreaterThan(Integer marks);
 Optional<Student> findByEmailIgnoreCase(String email);

}

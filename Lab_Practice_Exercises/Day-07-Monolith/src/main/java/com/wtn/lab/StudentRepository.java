package com.wtn.lab;
import org.springframework.data.jpa.repository.*;
 import org.springframework.data.repository.query.Param;
 import java.util.*;
 public interface StudentRepository extends JpaRepository<Student,Long> {
 List<Student> findByDepartment(String department);
 List<Student> findByStudentName(String studentName);
 List<Student> findByMarksGreaterThan(Integer marks);
 Optional<Student> findByEmailIgnoreCase(String email);
  @Query("select s from Student s where s.department = :dept and s.marks >= :minimum") List<Student> qualified(@Param("dept") String department,@Param("minimum") int minimum);
 @Query("select avg(s.marks) from Student s where s.department = :dept") Double average(@Param("dept") String department);
}

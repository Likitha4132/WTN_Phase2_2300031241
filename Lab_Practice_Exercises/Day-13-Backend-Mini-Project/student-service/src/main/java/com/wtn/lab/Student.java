package com.wtn.lab;
import jakarta.persistence.*; import jakarta.validation.constraints.*;
 @Entity @Table(name="student_records") public class Student {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public String studentName; public String department; public String email; public Integer marks;}

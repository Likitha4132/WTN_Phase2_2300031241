package com.wtn.lab;
import jakarta.persistence.*; import jakarta.validation.constraints.*;
 @Entity @Table(name="course_records") public class Course {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public String courseName; public Integer credits;}

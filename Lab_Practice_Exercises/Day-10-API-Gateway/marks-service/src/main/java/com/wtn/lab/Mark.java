package com.wtn.lab;
import jakarta.persistence.*; import jakarta.validation.constraints.*;
 @Entity @Table(name="mark_records") public class Mark {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public Long studentId; public Long courseId; public Integer marks;}

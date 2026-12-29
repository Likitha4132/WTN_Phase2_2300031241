package com.wtn.lab;
import jakarta.persistence.*; @Entity public class Mark { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public Long studentId;public Long courseId;public Integer score; }

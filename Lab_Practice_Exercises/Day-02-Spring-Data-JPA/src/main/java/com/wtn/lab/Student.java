package com.wtn.lab;
import jakarta.persistence.*;
@Entity @Table(name="students", uniqueConstraints=@UniqueConstraint(columnNames="email"))
 public class Student {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 public Long studentId;
 public String studentName;
 public String department;
 public String email;
 public Integer marks;
}

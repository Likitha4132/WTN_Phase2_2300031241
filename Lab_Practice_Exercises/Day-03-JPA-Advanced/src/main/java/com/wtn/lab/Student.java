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
 @OneToOne(cascade=CascadeType.ALL,orphanRemoval=true) public Address address;
 @ManyToOne @com.fasterxml.jackson.annotation.JsonIgnoreProperties("students") public Department departmentInfo;
 @ManyToMany @JoinTable(name="student_courses",joinColumns=@JoinColumn(name="student_id"),inverseJoinColumns=@JoinColumn(name="course_id"))
 public java.util.List<Course> courses=new java.util.ArrayList<>();
 }

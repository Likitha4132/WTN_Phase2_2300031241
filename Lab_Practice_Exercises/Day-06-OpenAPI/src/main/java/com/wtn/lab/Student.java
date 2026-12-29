package com.wtn.lab;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity @Table(name="students", uniqueConstraints=@UniqueConstraint(columnNames="email"))
 public class Student {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 public Long studentId;
 @NotBlank(message="Student name cannot be empty")
 public String studentName;
 public String department;
 @NotBlank @Email(message="Email must be valid")
 public String email;
 @NotNull @Min(value=0,message="Marks must be between 0 and 100") @Max(value=100,message="Marks must be between 0 and 100")
 public Integer marks;
 @OneToOne(cascade=CascadeType.ALL,orphanRemoval=true) public Address address;
 @ManyToOne @com.fasterxml.jackson.annotation.JsonIgnoreProperties("students") public Department departmentInfo;
 @ManyToMany @JoinTable(name="student_courses",joinColumns=@JoinColumn(name="student_id"),inverseJoinColumns=@JoinColumn(name="course_id"))
 public java.util.List<Course> courses=new java.util.ArrayList<>();
 }

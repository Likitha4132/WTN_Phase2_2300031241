package com.wtn.lab;
import jakarta.persistence.*; import com.fasterxml.jackson.annotation.JsonIgnoreProperties; import java.util.*;
 @Entity public class Department { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public String name;
 @OneToMany(mappedBy="departmentInfo") @JsonIgnoreProperties({"departmentInfo","courses","address"}) public List<Student> students=new ArrayList<>(); }

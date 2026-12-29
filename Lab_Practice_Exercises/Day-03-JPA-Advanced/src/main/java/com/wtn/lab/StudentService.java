package com.wtn.lab;
import java.util.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
 @Service @Transactional public class StudentService {
 private final StudentRepository repository; public StudentService(StudentRepository repository){this.repository=repository;}
 public List<Student> all(){return repository.findAll();}
 public Student get(long id){return repository.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"Student not found"));}
 private void check(Student s,Long id){}
 public Student create(Student s){check(s,null);s.studentId=null;return repository.saveAndFlush(s);}
 public Student update(long id,Student input){Student s=get(id);check(input,id);s.studentName=input.studentName;s.department=input.department;s.email=input.email;s.marks=input.marks;return repository.saveAndFlush(s);}
 public void delete(long id){repository.delete(get(id));}
 }

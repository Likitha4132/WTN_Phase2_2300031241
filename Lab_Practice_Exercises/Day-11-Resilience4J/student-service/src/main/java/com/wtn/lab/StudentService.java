package com.wtn.lab;
import java.util.*;import org.springframework.stereotype.Service;import org.springframework.http.HttpStatus;import org.springframework.web.server.ResponseStatusException;
 @Service public class StudentService {
 private final StudentRepository repository;
 public StudentService(StudentRepository repository){this.repository=repository;}
 public List<Student> all(){return repository.findAll();}
 public Student get(long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Record not found"));}
 private void validate(Student s){if(s.studentName==null||s.studentName.isBlank()||s.email==null||!s.email.contains("@")||s.marks==null||s.marks<0||s.marks>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid student details");}
 public Student create(Student s){validate(s);s.id=null;Student saved=repository.saveAndFlush(s);return saved;}
 public Student update(long id,Student s){get(id);validate(s);s.id=id;return repository.saveAndFlush(s);}
 public void delete(long id){repository.delete(get(id));}
 }

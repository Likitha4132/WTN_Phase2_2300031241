package com.wtn.lab;
import java.util.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
 @Service @Transactional public class StudentService {
 private final StudentRepository repository; public StudentService(StudentRepository repository){this.repository=repository;}
 public List<Student> all(){return repository.findAll();}
 public Student get(long id){return repository.findById(id).orElseThrow(()->new StudentNotFoundException("Student "+id+" not found"));}
 private void check(Student s,Long id){if(s.marks==null||s.marks<0||s.marks>100)throw new InvalidMarksException("Marks must be between 0 and 100");
 if(s.email!=null)repository.findByEmailIgnoreCase(s.email).ifPresent(old->{if(!java.util.Objects.equals(old.studentId,id))throw new DuplicateStudentException("Email already exists");});}
 public Student create(Student s){check(s,null);s.studentId=null;return repository.saveAndFlush(s);}
 public Student update(long id,Student input){Student s=get(id);check(input,id);s.studentName=input.studentName;s.department=input.department;s.email=input.email;s.marks=input.marks;return repository.saveAndFlush(s);}
 public void delete(long id){repository.delete(get(id));}
  public Student updateMarks(long id,Integer marks){Student s=get(id);if(marks==null||marks<0||marks>100)throw new InvalidMarksException("Marks must be between 0 and 100");s.marks=marks;return repository.saveAndFlush(s);}
 }

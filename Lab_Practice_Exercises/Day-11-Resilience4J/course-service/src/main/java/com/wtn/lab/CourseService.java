package com.wtn.lab;
import java.util.*;import org.springframework.stereotype.Service;import org.springframework.http.HttpStatus;import org.springframework.web.server.ResponseStatusException;
 @Service public class CourseService {
 private final CourseRepository repository;
 public CourseService(CourseRepository repository){this.repository=repository;}
 public List<Course> all(){return repository.findAll();}
 public Course get(long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Record not found"));}
 private void validate(Course s){if(s.courseName==null||s.courseName.isBlank()||s.credits==null||s.credits<1)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid course");}
 public Course create(Course s){validate(s);s.id=null;Course saved=repository.saveAndFlush(s);return saved;}
 public Course update(long id,Course s){get(id);validate(s);s.id=id;return repository.saveAndFlush(s);}
 public void delete(long id){repository.delete(get(id));}
 }

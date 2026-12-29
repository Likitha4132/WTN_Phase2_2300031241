package com.wtn.lab;
import org.springframework.web.bind.annotation.*; import org.springframework.http.*; import java.util.*;
 @RestController @CrossOrigin(origins={"http://localhost:5173","http://localhost:4200"}) public class RelationshipController {
 private final StudentRepository students; private final DepartmentRepository departments; private final CourseRepository courses;
 public RelationshipController(StudentRepository s,DepartmentRepository d,CourseRepository c){ students=s;departments=d;courses=c; }
 @PostMapping("/departments") @ResponseStatus(HttpStatus.CREATED) Department department(@RequestBody Department value){value.id=null;return departments.save(value);}
 @GetMapping("/departments") List<Department> departments(){return departments.findAll();}
 @PostMapping("/courses") @ResponseStatus(HttpStatus.CREATED) Course course(@RequestBody Course value){value.id=null;return courses.save(value);}
 @GetMapping("/courses") List<Course> courses(){return courses.findAll();}
 public record Link(Long departmentId,List<Long> courseIds,Address address){}
 @PutMapping("/students/{id}/relationships") Student link(@PathVariable long id,@RequestBody Link body){
 Student s=students.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));
 Department d=departments.findById(body.departmentId()).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND,"Department not found"));
 List<Course> selected=courses.findAllById(body.courseIds()); if(selected.size()!=new HashSet<>(body.courseIds()).size())throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND,"Course not found");
 s.departmentInfo=d;s.department=d.name;s.courses=new ArrayList<>(selected);if(body.address()!=null){body.address().id=null;s.address=body.address();}return students.save(s);
 }
 }

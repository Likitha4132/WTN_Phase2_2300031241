package com.wtn.lab;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
 @RestController @RequestMapping("/api/students") @CrossOrigin(origins={"http://localhost:5173","http://localhost:4200"})
 public class StudentController {
 private final StudentService service;private final CourseClient courses; 
 public StudentController(StudentService service,CourseClient courses){this.service=service;this.courses=courses;}
 @GetMapping List<Student> all(){return service.all();}
 @GetMapping("/{id}") Student get(@PathVariable long id){return service.get(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) Student create(@RequestBody Student body){return service.create(body);}
 @PutMapping("/{id}") Student update(@PathVariable long id,@RequestBody Student body){return service.update(id,body);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(@PathVariable long id){service.delete(id);}
 @GetMapping("/{id}/courses") Object courses(@PathVariable long id){service.get(id);return Map.of("studentId",id,"courses",courses.all());}
 }

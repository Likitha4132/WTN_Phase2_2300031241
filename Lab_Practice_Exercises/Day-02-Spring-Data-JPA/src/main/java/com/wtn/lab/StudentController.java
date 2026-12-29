package com.wtn.lab;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
 @RestController @RequestMapping("/students") @CrossOrigin(origins={"http://localhost:5173","http://localhost:4200"})
 public class StudentController {
 private final StudentService service;
 private final StudentRepository repository; public StudentController(StudentService service,StudentRepository repository){this.service=service;this.repository=repository;}
@GetMapping public List<Student> all(){return service.all();}
@GetMapping("/{id}") public Student get(@PathVariable long id){return service.get(id);}
@PostMapping @ResponseStatus(HttpStatus.CREATED) public Student create(@RequestBody Student student){return service.create(student);}
@PutMapping("/{id}") public Student update(@PathVariable long id,@RequestBody Student student){return service.update(id,student);}
@DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable long id){service.delete(id);}
@GetMapping("/department/{dept}") List<Student> department(@PathVariable String dept){return repository.findByDepartment(dept);}
 @GetMapping("/name/{name}") List<Student> name(@PathVariable String name){return repository.findByStudentName(name);}
 @GetMapping("/marks/greater-than/{marks}") List<Student> high(@PathVariable int marks){return repository.findByMarksGreaterThan(marks);}
 }

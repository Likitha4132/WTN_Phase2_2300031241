package com.wtn.lab;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
 @RestController @RequestMapping("/api/students") @CrossOrigin(origins={"http://localhost:5173","http://localhost:4200"})
 public class StudentController {
 private final StudentService service;private final CourseClient courses; private final io.github.resilience4j.circuitbreaker.CircuitBreaker cb;
 public StudentController(StudentService service,CourseClient courses,io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry registry){this.service=service;this.courses=courses;this.cb=registry.circuitBreaker("courses");}
 @GetMapping List<Student> all(){return service.all();}
 @GetMapping("/{id}") Student get(@PathVariable long id){return service.get(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) Student create(@RequestBody Student body){return service.create(body);}
 @PutMapping("/{id}") Student update(@PathVariable long id,@RequestBody Student body){return service.update(id,body);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(@PathVariable long id){service.delete(id);}
 @GetMapping("/{id}/courses") Object courses(@PathVariable long id){service.get(id);
 try{return Map.of("studentId",id,"courses",cb.executeSupplier(courses::all),"fallback",false,"state",cb.getState().name());}
 catch(Exception ex){return Map.of("studentId",id,"courses",List.of(),"fallback",true,"message","Course service temporarily unavailable","state",cb.getState().name());}}
 @GetMapping("/course-breaker") Object state(){return Map.of("state",cb.getState().name(),"failureRate",cb.getMetrics().getFailureRate());}
 }

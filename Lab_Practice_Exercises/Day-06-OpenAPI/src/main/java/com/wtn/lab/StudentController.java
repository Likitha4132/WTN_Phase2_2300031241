package com.wtn.lab;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
 @RestController @RequestMapping("/students") @CrossOrigin(origins={"http://localhost:5173","http://localhost:4200"})
 public class StudentController {
 private final StudentService service;
 private final StudentRepository repository; public StudentController(StudentService service,StudentRepository repository){this.service=service;this.repository=repository;}
@io.swagger.v3.oas.annotations.Operation(summary="List students")
@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="200",description="Student list")
@GetMapping public List<Student> all(){return service.all();}
@io.swagger.v3.oas.annotations.Operation(summary="Get student by ID")
@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="200",description="Student details")
@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="404",description="Student not found")
@GetMapping("/{id}") public Student get(@io.swagger.v3.oas.annotations.Parameter(description="Unique student ID") @PathVariable long id){return service.get(id);}
@io.swagger.v3.oas.annotations.Operation(summary="Register a student")
@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="201",description="Student created")
@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="400",description="Invalid request")
@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="409",description="Duplicate student")
@PostMapping @ResponseStatus(HttpStatus.CREATED) public Student create(@jakarta.validation.Valid @RequestBody Student student){return service.create(student);}
@io.swagger.v3.oas.annotations.Operation(summary="Update a student")
@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="200",description="Student updated")
@PutMapping("/{id}") public Student update(@io.swagger.v3.oas.annotations.Parameter(description="Unique student ID") @PathVariable long id,@jakarta.validation.Valid @RequestBody Student student){return service.update(id,student);}
@io.swagger.v3.oas.annotations.Operation(summary="Delete a student")
@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="204",description="Student deleted")
@DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@io.swagger.v3.oas.annotations.Parameter(description="Unique student ID") @PathVariable long id){service.delete(id);}
@GetMapping("/department/{dept}") List<Student> department(@PathVariable String dept){return repository.findByDepartment(dept);}
 @GetMapping("/name/{name}") List<Student> name(@PathVariable String name){return repository.findByStudentName(name);}
 @GetMapping("/marks/greater-than/{marks}") List<Student> high(@PathVariable int marks){return repository.findByMarksGreaterThan(marks);}
 @GetMapping("/page") org.springframework.data.domain.Page<Student> page(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="3") int size,@RequestParam(defaultValue="studentName") String sort,@RequestParam(defaultValue="asc") String direction){
 if(!Set.of("studentName","marks","studentId").contains(sort)||page<0||size<1||size>100)throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid page parameters");
 return repository.findAll(org.springframework.data.domain.PageRequest.of(page,size,org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.fromString(direction),sort)));}
 @GetMapping("/qualified") List<Student> qualified(@RequestParam String department,@RequestParam int minimum){return repository.qualified(department,minimum);}
 @GetMapping("/average") Map<String,Object> average(@RequestParam String department){Double avg=repository.average(department);return Map.of("department",department,"average",avg==null?0:avg);}
 public record MarksRequest(Integer marks){}
 @PatchMapping("/{id}/marks") Student patch(@PathVariable long id,@RequestBody MarksRequest request){return service.updateMarks(id,request.marks());}
 }

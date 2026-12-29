package com.wtn.lab;
import org.springframework.web.bind.annotation.*;import org.springframework.http.*;import java.util.*;
 @RestController @RequestMapping("/marks") public class MarksController {
 private final MarkRepository marks;private final StudentService students;private final CourseRepository courses;
 public MarksController(MarkRepository m,StudentService s,CourseRepository c){marks=m;students=s;courses=c;}
 @GetMapping List<Mark> list(){return marks.findAll();}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) Mark create(@RequestBody Mark m){students.get(m.studentId);if(!courses.existsById(m.courseId))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND,"Course not found");if(m.score==null||m.score<0||m.score>100)throw new InvalidMarksException("Invalid score");m.id=null;return marks.save(m);}
 }

package com.wtn.lab;
import org.springframework.web.bind.annotation.*; import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import java.util.*; import org.springframework.dao.DataIntegrityViolationException;
 @ControllerAdvice public class GlobalExceptionHandler {
 private ResponseEntity<Map<String,Object>> error(HttpStatus status,String code,String message,Map<String,String> fields){return ResponseEntity.status(status).body(Map.of("status",status.value(),"code",code,"message",message,"fieldErrors",fields));}
 @ExceptionHandler(StudentNotFoundException.class) ResponseEntity<Map<String,Object>> notFound(StudentNotFoundException e){return error(HttpStatus.NOT_FOUND,"STUDENT_NOT_FOUND",e.getMessage(),Map.of());}
 @ExceptionHandler(DuplicateStudentException.class) ResponseEntity<Map<String,Object>> duplicate(DuplicateStudentException e){return error(HttpStatus.CONFLICT,"DUPLICATE_STUDENT",e.getMessage(),Map.of());}
 @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<Map<String,Object>> conflict(DataIntegrityViolationException e){return error(HttpStatus.CONFLICT,"DATA_CONFLICT","Database constraint violation",Map.of());}
 @ExceptionHandler(InvalidMarksException.class) ResponseEntity<Map<String,Object>> marks(InvalidMarksException e){return error(HttpStatus.BAD_REQUEST,"INVALID_MARKS",e.getMessage(),Map.of("marks","Marks must be between 0 and 100"));}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<Map<String,Object>> validate(MethodArgumentNotValidException e){Map<String,String> fields=new TreeMap<>();e.getBindingResult().getFieldErrors().forEach(f->fields.put(f.getField(),f.getDefaultMessage()));return error(HttpStatus.BAD_REQUEST,"VALIDATION_FAILED","Request validation failed",fields);}
 }

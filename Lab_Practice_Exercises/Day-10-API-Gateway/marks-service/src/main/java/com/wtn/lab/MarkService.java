package com.wtn.lab;
import java.util.*;import org.springframework.stereotype.Service;import org.springframework.http.HttpStatus;import org.springframework.web.server.ResponseStatusException;
 @Service public class MarkService {
 private final MarkRepository repository;
 public MarkService(MarkRepository repository){this.repository=repository;}
 public List<Mark> all(){return repository.findAll();}
 public Mark get(long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Record not found"));}
 private void validate(Mark s){if(s.studentId==null||s.courseId==null||s.marks==null||s.marks<0||s.marks>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid marks");}
 public Mark create(Mark s){validate(s);s.id=null;Mark saved=repository.saveAndFlush(s);return saved;}
 public Mark update(long id,Mark s){get(id);validate(s);s.id=id;return repository.saveAndFlush(s);}
 public void delete(long id){repository.delete(get(id));}
 }

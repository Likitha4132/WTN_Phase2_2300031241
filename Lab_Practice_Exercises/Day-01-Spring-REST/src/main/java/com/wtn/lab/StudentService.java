package com.wtn.lab;
import java.util.*; import java.util.concurrent.*;import java.util.concurrent.atomic.*;import org.springframework.stereotype.Service;
 @Service public class StudentService {
 private final Map<Long,Student> data=new ConcurrentHashMap<>();private final AtomicLong seq=new AtomicLong();
 public List<Student> all(){return data.values().stream().sorted(java.util.Comparator.comparing(s->s.studentId)).toList();}
 public Student get(long id){Student s=data.get(id);if(s==null)throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);return s;}
 public Student create(Student s){s.studentId=seq.incrementAndGet();data.put(s.studentId,s);return s;}
 public Student update(long id,Student s){get(id);s.studentId=id;data.put(id,s);return s;}
 public void delete(long id){get(id);data.remove(id);}
 }

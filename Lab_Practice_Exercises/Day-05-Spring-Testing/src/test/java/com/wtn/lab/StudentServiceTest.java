package com.wtn.lab;
 import org.junit.jupiter.api.*;import org.junit.jupiter.api.extension.ExtendWith;import org.mockito.*;import org.mockito.junit.jupiter.MockitoExtension;import java.util.*;
 import static org.mockito.Mockito.*;import static org.junit.jupiter.api.Assertions.*;
 @ExtendWith(MockitoExtension.class) class StudentServiceTest{
 @Mock StudentRepository repository;@InjectMocks StudentService service;
 private Student sample(){Student s=new Student();s.studentId=1L;s.studentName="Ananya";s.email="a@example.test";s.marks=85;return s;}
 @Test void create(){Student s=sample();when(repository.findByEmailIgnoreCase(s.email)).thenReturn(Optional.empty());when(repository.saveAndFlush(s)).thenReturn(s);assertEquals("Ananya",service.create(s).studentName);verify(repository).saveAndFlush(s);}
 @Test void retrieval(){when(repository.findById(1L)).thenReturn(Optional.of(sample()));assertEquals(85,service.get(1).marks);verify(repository).findById(1L);}
 @Test void missing(){when(repository.findById(99L)).thenReturn(Optional.empty());assertThrows(StudentNotFoundException.class,()->service.get(99));}
 @Test void deletion(){Student s=sample();when(repository.findById(1L)).thenReturn(Optional.of(s));service.delete(1);verify(repository).delete(s);}
 }

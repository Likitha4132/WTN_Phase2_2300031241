package com.wtn.lab;
 import org.junit.jupiter.api.Test;import org.junit.jupiter.api.extension.ExtendWith;import org.mockito.*;import org.mockito.junit.jupiter.MockitoExtension;import org.springframework.beans.factory.ObjectProvider;import java.util.*;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
 @ExtendWith(MockitoExtension.class) class StudentServiceTest{
 @Mock StudentRepository repository;@Mock ObjectProvider<RegistrationPublisher> publisher;@InjectMocks StudentService service;
 @Test void returnsStudents(){when(repository.findAll()).thenReturn(List.of(new Student()));assertEquals(1,service.all().size());verify(repository).findAll();}
 @Test void missingStudent(){when(repository.findById(99L)).thenReturn(Optional.empty());assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.get(99));}
 }

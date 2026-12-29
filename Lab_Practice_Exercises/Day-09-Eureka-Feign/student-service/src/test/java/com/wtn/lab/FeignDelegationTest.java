package com.wtn.lab;
import org.junit.jupiter.api.Test;import java.util.*;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
class FeignDelegationTest {
 @Test void controllerReturnsCourseClientResponse(){StudentService service=mock(StudentService.class);CourseClient client=mock(CourseClient.class);
 when(service.get(1L)).thenReturn(new Student());when(client.all()).thenReturn(List.of(Map.of("courseName","Embedded Systems")));
 StudentController controller=new StudentController(service,client);
 Map<?,?> response=(Map<?,?>)controller.courses(1L);assertEquals(1L,response.get("studentId"));assertEquals(1,((List<?>)response.get("courses")).size());verify(client).all();verify(service).get(1L);
 System.out.println("StudentController delegated to the mocked OpenFeign course client and returned its course data.");
 }
}

package com.wtn.lab;
import org.junit.jupiter.api.Test;import org.springframework.kafka.core.KafkaTemplate;import com.fasterxml.jackson.databind.ObjectMapper;import java.util.concurrent.CompletableFuture;import org.mockito.ArgumentCaptor;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
class RegistrationPublisherTest{
 @Test void publishesRegistrationEvent() throws Exception{
 @SuppressWarnings("unchecked") KafkaTemplate<String,String> kafka=mock(KafkaTemplate.class);
 when(kafka.send(eq("student-events"),eq("7"),anyString())).thenReturn(CompletableFuture.completedFuture(null));
 Student s=new Student();s.id=7L;s.studentName="Ananya Rao";ObjectMapper mapper=new ObjectMapper();new RegistrationPublisher(kafka,mapper).publish(s);
 ArgumentCaptor<String> payload=ArgumentCaptor.forClass(String.class);verify(kafka).send(eq("student-events"),eq("7"),payload.capture());assertEquals("STUDENT_REGISTERED",mapper.readTree(payload.getValue()).get("type").asText());System.out.println("Producer payload verified using mocked KafkaTemplate: "+payload.getValue());
 }
}

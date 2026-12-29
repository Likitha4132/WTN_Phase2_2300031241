package com.wtn.lab;
import org.junit.jupiter.api.Test;import com.fasterxml.jackson.databind.ObjectMapper;import org.mockito.ArgumentCaptor;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
class RegistrationConsumerTest{
 @Test void receivesAndPersistsRegistration() throws Exception{
 RegistrationEventRepository repo=mock(RegistrationEventRepository.class);RegistrationConsumer consumer=new RegistrationConsumer(repo,new ObjectMapper());
 consumer.receive("{\"type\":\"STUDENT_REGISTERED\",\"studentId\":7,\"studentName\":\"Ananya Rao\"}");
 ArgumentCaptor<RegistrationEvent> event=ArgumentCaptor.forClass(RegistrationEvent.class);verify(repo).save(event.capture());assertEquals(7L,event.getValue().studentId);assertEquals("Ananya Rao",event.getValue().studentName);
 System.out.println("Consumer deserialized actual event payload and invoked repository save (mocked repository).");
 }
}

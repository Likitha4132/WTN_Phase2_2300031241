package com.wtn.lab;
import org.springframework.kafka.annotation.KafkaListener;import org.springframework.stereotype.Component;import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;import com.fasterxml.jackson.databind.ObjectMapper;
 @Component @ConditionalOnProperty(name="lab.kafka.enabled",havingValue="true") public class RegistrationConsumer{
 private final RegistrationEventRepository events;private final ObjectMapper mapper;
 public RegistrationConsumer(RegistrationEventRepository e,ObjectMapper m){events=e;mapper=m;}
 @KafkaListener(topics="student-events") public void receive(String json)throws Exception{var node=mapper.readTree(json);RegistrationEvent event=new RegistrationEvent();event.studentId=node.get("studentId").asLong();event.studentName=node.get("studentName").asText();event.eventType=node.get("type").asText();events.save(event);System.out.println("Registration received: "+event.studentId+" ("+event.studentName+")");}
 }

package com.wtn.lab;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;import org.springframework.kafka.core.KafkaTemplate;import org.springframework.stereotype.Component;import org.springframework.context.annotation.Bean;import org.springframework.kafka.config.TopicBuilder;import org.apache.kafka.clients.admin.NewTopic;import com.fasterxml.jackson.databind.ObjectMapper;import java.util.Map;
 @Component @ConditionalOnProperty(name="lab.kafka.enabled",havingValue="true") public class RegistrationPublisher{
 private final KafkaTemplate<String,String> kafka;private final ObjectMapper mapper;
 public RegistrationPublisher(KafkaTemplate<String,String> k,ObjectMapper m){kafka=k;mapper=m;}
 @Bean NewTopic studentEvents(){return TopicBuilder.name("student-events").partitions(1).replicas(1).build();}
 public void publish(Student s){try{String json=mapper.writeValueAsString(Map.of("type","STUDENT_REGISTERED","studentId",s.id,"studentName",s.studentName));kafka.send("student-events",s.id.toString(),json).whenComplete((r,e)->{if(e==null)System.out.println("Published "+json);else System.err.println("Kafka delivery failed: "+e.getMessage());});}catch(Exception ex){throw new IllegalStateException("Cannot serialize registration event",ex);}}
 }

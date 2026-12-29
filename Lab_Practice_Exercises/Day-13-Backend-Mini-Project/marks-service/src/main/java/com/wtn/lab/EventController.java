package com.wtn.lab;
import org.springframework.web.bind.annotation.*;import java.util.*;
 @RestController public class EventController{private final RegistrationEventRepository events;public EventController(RegistrationEventRepository r){events=r;}@GetMapping("/api/marks/events") List<RegistrationEvent> all(){return events.findAll();}}

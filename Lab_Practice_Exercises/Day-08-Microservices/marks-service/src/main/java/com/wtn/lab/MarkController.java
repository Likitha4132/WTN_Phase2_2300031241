package com.wtn.lab;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
 @RestController @RequestMapping("/api/marks") @CrossOrigin(origins={"http://localhost:5173","http://localhost:4200"})
 public class MarkController {
 private final MarkService service;
 public MarkController(MarkService service){this.service=service;}
 @GetMapping List<Mark> all(){return service.all();}
 @GetMapping("/{id}") Mark get(@PathVariable long id){return service.get(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) Mark create(@RequestBody Mark body){return service.create(body);}
 @PutMapping("/{id}") Mark update(@PathVariable long id,@RequestBody Mark body){return service.update(id,body);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(@PathVariable long id){service.delete(id);}

 }

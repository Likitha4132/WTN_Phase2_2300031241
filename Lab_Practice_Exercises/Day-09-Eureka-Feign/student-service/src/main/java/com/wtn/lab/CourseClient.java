package com.wtn.lab;
import org.springframework.cloud.openfeign.FeignClient;import org.springframework.web.bind.annotation.GetMapping;import java.util.*;
 @FeignClient(name="course-service",url="${course.base-url:}") public interface CourseClient{@GetMapping("/api/courses") List<Map<String,Object>> all();}

package com.busrise.common;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.Map;

@RestController
class CommonController {
    @GetMapping("/health") Map<String,Object> health(){return Api.obj("status","UP");}
}

@RestControllerAdvice
class ErrorHandler {
    @ExceptionHandler(Api.ApiException.class) ResponseEntity<Map<String,Object>> error(Api.ApiException e){return ResponseEntity.status(e.status).body(Api.obj("message",e.getMessage()));}
    @ExceptionHandler({IllegalArgumentException.class,HttpMessageNotReadableException.class}) ResponseEntity<Map<String,Object>> bad(Exception e){return ResponseEntity.badRequest().body(Api.obj("message","Invalid request data."));}
}

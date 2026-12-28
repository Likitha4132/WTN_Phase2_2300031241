package com.busrise.gateway;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

@RestController
public class GatewayController {
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    @GetMapping("/health") Map<String,String> health(){return Map.of("status","UP");}
    @RequestMapping("/api/**") ResponseEntity<byte[]> forward(HttpServletRequest request){
        String path=request.getRequestURI();
        int port;String service;
        if(path.startsWith("/api/auth/")){port=8081;service="AUTH";}
        else if(path.startsWith("/api/passengers/")){port=8082;service="PASSENGER";}
        else if(path.equals("/api/buses")||path.startsWith("/api/admin/buses")){port=8083;service="BUS";}
        else if(path.equals("/api/routes")||path.equals("/api/search")||path.startsWith("/api/admin/routes")||path.startsWith("/api/admin/schedules")){port=8084;service="ROUTE";}
        else if(path.equals("/api/bookings")||path.startsWith("/api/bookings/")){port=8085;service="BOOKING";}
        else if(path.equals("/api/notifications")){port=8087;service="NOTIFICATION";}
        else return error(404,"Endpoint not found.");
        try {
            byte[] body=request.getInputStream().readNBytes(65537);
            if(body.length>65536)return error(413,"Request is too large.");
            String base=System.getenv().getOrDefault("BUS_"+service+"_URL","http://127.0.0.1:"+port);
            String query=request.getQueryString()==null?"":"?"+request.getQueryString();
            HttpRequest.Builder b=HttpRequest.newBuilder(URI.create(base+path+query)).timeout(Duration.ofSeconds(30));
            if(request.getHeader("Authorization")!=null)b.header("Authorization",request.getHeader("Authorization"));
            if(request.getContentType()!=null)b.header("Content-Type",request.getContentType());
            b.method(request.getMethod(),body.length==0?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofByteArray(body));
            HttpResponse<byte[]> response=http.send(b.build(),HttpResponse.BodyHandlers.ofByteArray());
            HttpHeaders headers=new HttpHeaders();
            response.headers().firstValue("content-type").ifPresent(v->headers.set("Content-Type",v));
            response.headers().firstValue("content-disposition").ifPresent(v->headers.set("Content-Disposition",v));
            headers.set("Cache-Control","no-store");
            return new ResponseEntity<>(response.body(),headers,HttpStatusCode.valueOf(response.statusCode()));
        }catch(Exception e){return error(503,"The service is unavailable. Please try again.");}
    }
    private ResponseEntity<byte[]> error(int code,String msg){return ResponseEntity.status(code).contentType(MediaType.APPLICATION_JSON).body(("{\"message\":\""+msg+"\"}").getBytes(StandardCharsets.UTF_8));}
}

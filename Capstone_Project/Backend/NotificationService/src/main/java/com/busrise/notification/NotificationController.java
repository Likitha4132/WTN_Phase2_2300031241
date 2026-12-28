package com.busrise.notification;
import com.busrise.common.*;
import static com.busrise.common.Api.*;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
public class NotificationController {
    private final Store store;
    public NotificationController(Store store){this.store=store;}
    @PostMapping("/internal/notifications") synchronized Map<String,Object> create(@RequestHeader(value="X-Internal-Key",required=false) String key,@RequestBody Map<String,Object> body){
        Security.internal(key);String eventId=required(body,"eventId",100);
        Map<String,Object> event=store.get("notifications",eventId).orElseGet(()->{
            Map<String,Object> n=obj("id",eventId,"passengerId",required(body,"passengerId",50),"title",required(body,"title",120),"message",required(body,"message",300),"createdAt",Instant.now().toString());
            store.put("notifications",eventId,n);return n;
        });return event;
    }
    @GetMapping("/api/notifications") Map<String,Object> list(@RequestHeader(value="Authorization",required=false) String auth){
        String id=str(Security.user(auth),"id");return obj("notifications",store.all("notifications").stream().filter(n->id.equals(n.get("passengerId"))).sorted(Comparator.comparing((Map<String,Object> n)->str(n,"createdAt")).reversed()).toList());
    }
}

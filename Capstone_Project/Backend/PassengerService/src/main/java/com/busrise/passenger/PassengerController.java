package com.busrise.passenger;
import com.busrise.common.*;
import static com.busrise.common.Api.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/passengers")
public class PassengerController {
    private final Store store;
    public PassengerController(Store store){this.store=store;}
    @GetMapping("/me") public synchronized Map<String,Object> get(@RequestHeader(value="Authorization",required=false) String auth){
        Map<String,Object> user=Security.user(auth);String key=str(user,"id");
        return store.get("profiles",key).orElseGet(()->{
            Map<String,Object> profile=obj("id",key,"name",user.get("name"),"email",user.get("email"),"phone","");
            store.put("profiles",key,profile);return profile;
        });
    }
    @PutMapping("/me") public synchronized Map<String,Object> update(@RequestHeader(value="Authorization",required=false) String auth,@RequestBody Map<String,Object> body){
        Map<String,Object> profile=get(auth);
        profile.put("name",required(body,"name",80));String phone=str(body,"phone");
        if(!phone.isEmpty()&&!phone.matches("[+0-9 ()-]{7,20}"))throw bad("Enter a valid phone number.");
        profile.put("phone",phone);store.put("profiles",str(profile,"id"),profile);return profile;
    }
}

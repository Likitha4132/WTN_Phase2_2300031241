package com.busrise.auth;

import com.busrise.common.*;
import static com.busrise.common.Api.*;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;
import java.util.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final Store store;
    public AuthController(Store store){this.store=store;}
    @PostConstruct void seed(){
        seedAccount("admin-001","BusRise Admin","admin@busrise.test","Admin@123","ADMIN");
        seedAccount("demo-001","Demo Passenger","passenger@busrise.test","Passenger@123","PASSENGER");
    }
    private void seedAccount(String id,String name,String email,String password,String role){
        if(store.get("users",email).isEmpty())store.put("users",email,obj("id",id,"name",name,"email",email,"role",role,"passwordHash",Security.hashPassword(password)));
    }
    @PostMapping("/register") public synchronized Map<String,Object> register(@RequestBody Map<String,Object> body){
        String name=required(body,"name",80),email=required(body,"email",150).toLowerCase(Locale.ROOT),password=required(body,"password",100);
        if(!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))throw bad("Enter a valid email address.");
        if(password.length()<8)throw bad("Password must be at least 8 characters.");
        if(store.get("users",email).isPresent())throw conflict("An account already exists for this email.");
        Map<String,Object> account=obj("id",id(),"name",name,"email",email,"role","PASSENGER","passwordHash",Security.hashPassword(password));
        store.put("users",email,account);return session(account);
    }
    @PostMapping("/login") public Map<String,Object> login(@RequestBody Map<String,Object> body){
        String email=required(body,"email",150).toLowerCase(Locale.ROOT),password=required(body,"password",100);
        Map<String,Object> account=store.get("users",email).orElseThrow(()->new ApiException(401,"Incorrect email or password."));
        if(!Security.verifyPassword(password,str(account,"passwordHash")))throw new ApiException(401,"Incorrect email or password.");
        return session(account);
    }
    @GetMapping("/me") public Map<String,Object> me(@RequestHeader(value="Authorization",required=false) String auth){
        return Security.user(auth);
    }
    private Map<String,Object> session(Map<String,Object> account){return obj("token",Security.token(account),"user",obj("id",account.get("id"),"name",account.get("name"),"email",account.get("email"),"role",account.get("role")));}
}

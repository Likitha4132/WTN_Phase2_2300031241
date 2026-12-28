package com.busrise.route;

import com.busrise.common.*;
import static com.busrise.common.Api.*;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;
import java.time.*;
import java.util.*;

@RestController
public class RouteController {
    private final Store store; private final Client client;
    public RouteController(Store store,Client client){this.store=store;this.client=client;}
    @PostConstruct void seed(){
        if(store.all("routes").isEmpty()){
            routeSeed("r1","Vijayawada","Hyderabad",275);
            routeSeed("r2","Hyderabad","Vijayawada",275);
            routeSeed("r3","Vijayawada","Visakhapatnam",350);
            routeSeed("r4","Guntur","Hyderabad",285);
            routeSeed("r5","Hyderabad","Bengaluru",570);
        }
        if(store.all("schedules").isEmpty()){
            scheduleSeed("s1","r1","bus1","21:30","03:30",899);
            scheduleSeed("s2","r1","bus2","07:00","13:00",649);
            scheduleSeed("s3","r1","bus3","14:15","20:45",479);
            scheduleSeed("s4","r1","bus4","23:00","05:15",1099);
            scheduleSeed("s5","r2","bus5","08:00","14:30",659);
            scheduleSeed("s6","r3","bus6","06:00","13:15",699);
            scheduleSeed("s7","r4","bus7","22:00","04:30",849);
            scheduleSeed("s8","r5","bus8","20:00","07:00",1299);
        }
    }
    void routeSeed(String id,String from,String to,int km){store.put("routes",id,obj("id",id,"from",from,"to",to,"distanceKm",km,"active",true));}
    void scheduleSeed(String id,String routeId,String busId,String depart,String arrive,int price){store.put("schedules",id,obj("id",id,"routeId",routeId,"busId",busId,"departure",depart,"arrival",arrive,"price",price,"active",true));}
    @GetMapping("/api/routes") Map<String,Object> routes(){return obj("routes",store.all("routes").stream().filter(r->Boolean.TRUE.equals(r.get("active"))).toList());}
    @GetMapping("/api/search") Map<String,Object> search(@RequestParam String from,@RequestParam String to,@RequestParam String date){
        journeyDate(date); if(from.equalsIgnoreCase(to))throw bad("Choose different origin and destination cities.");
        List<Map<String,Object>> trips=new ArrayList<>();
        for(Map<String,Object> schedule:store.all("schedules")){
            Map<String,Object> route=store.require("routes",str(schedule,"routeId"),"Route not found.");
            if(!from.equalsIgnoreCase(str(route,"from"))||!to.equalsIgnoreCase(str(route,"to"))||!Boolean.TRUE.equals(schedule.get("active"))||!Boolean.TRUE.equals(route.get("active")))continue;
            Map<String,Object> trip=trip(schedule,route,date,false);
            if(!Boolean.TRUE.equals(trip.get("active"))||departed(trip))continue;
            Map<String,Object> available=client.get("booking",8085,"/internal/availability?tripId="+Client.query(str(trip,"id"))+"&capacity="+trip.get("seatCount"));
            trip.put("availableSeats",available.get("availableSeats"));trips.add(trip);
        }
        trips.sort(Comparator.comparing(t->str(t,"departure")));return obj("trips",trips);
    }
    @GetMapping("/internal/trips/{tripId}") Map<String,Object> internal(@RequestHeader(value="X-Internal-Key",required=false) String key,@PathVariable String tripId){
        Security.internal(key);int split=tripId.lastIndexOf('_');if(split<1)throw bad("Invalid trip ID.");
        String date=tripId.substring(split+1);journeyDate(date);
        Map<String,Object> s=store.require("schedules",tripId.substring(0,split),"Trip not found.");
        Map<String,Object> r=store.require("routes",str(s,"routeId"),"Route not found.");
        Map<String,Object> trip=trip(s,r,date,true);if(departed(trip))throw bad("This bus has already departed.");return trip;
    }
    private boolean departed(Map<String,Object> trip){return !LocalDateTime.parse(str(trip,"date")+"T"+str(trip,"departure")).isAfter(LocalDateTime.now(ZoneId.of("Asia/Kolkata")));}
    private Map<String,Object> trip(Map<String,Object> s,Map<String,Object> r,String date,boolean requireActive){
        Map<String,Object> bus=client.get("bus",8083,"/internal/buses/"+str(s,"busId"));
        boolean active=Boolean.TRUE.equals(s.get("active"))&&Boolean.TRUE.equals(r.get("active"))&&Boolean.TRUE.equals(bus.get("active"));
        if(requireActive&&!active)throw bad("This trip is no longer available.");
        LocalTime dep=LocalTime.parse(str(s,"departure")),arr=LocalTime.parse(str(s,"arrival"));long mins=Duration.between(dep,arr).toMinutes();if(mins<=0)mins+=1440;
        String arrivalDate=LocalDate.parse(date).plusDays(!arr.isAfter(dep)?1:0).toString();
        return obj("id",str(s,"id")+"_"+date,"scheduleId",s.get("id"),"date",date,"arrivalDate",arrivalDate,"from",r.get("from"),"to",r.get("to"),"distanceKm",r.get("distanceKm"),"departure",s.get("departure"),"arrival",s.get("arrival"),"durationMinutes",mins,"price",s.get("price"),"busId",bus.get("id"),"operator",bus.get("operator"),"busNumber",bus.get("busNumber"),"type",bus.get("type"),"seatCount",bus.get("seatCount"),"amenities",bus.get("amenities"),"active",active);
    }
    @GetMapping("/api/admin/routes") Map<String,Object> adminRoutes(@RequestHeader(value="Authorization",required=false) String auth){Security.admin(auth);return obj("routes",store.all("routes"));}
    @PostMapping("/api/admin/routes") synchronized Map<String,Object> addRoute(@RequestHeader(value="Authorization",required=false) String auth,@RequestBody Map<String,Object> body){
        Security.admin(auth);String from=required(body,"from",80),to=required(body,"to",80);
        if(from.equalsIgnoreCase(to))throw bad("Origin and destination must differ.");
        if(store.all("routes").stream().anyMatch(r->str(r,"from").equalsIgnoreCase(from)&&str(r,"to").equalsIgnoreCase(to)))throw conflict("Route already exists.");
        String id=id();Map<String,Object> route=obj("id",id,"from",from,"to",to,"distanceKm",number(body,"distanceKm",1,5000),"active",true);store.put("routes",id,route);return route;
    }
    @PutMapping("/api/admin/routes/{id}") synchronized Map<String,Object> routeActive(@RequestHeader(value="Authorization",required=false) String auth,@PathVariable String id,@RequestBody Map<String,Object> body){
        Security.admin(auth);Map<String,Object> r=store.require("routes",id,"Route not found.");r.put("active",Boolean.TRUE.equals(body.get("active")));store.put("routes",id,r);return r;
    }
    @GetMapping("/api/admin/schedules") Map<String,Object> schedules(@RequestHeader(value="Authorization",required=false) String auth){Security.admin(auth);return obj("schedules",store.all("schedules"));}
    @PostMapping("/api/admin/schedules") synchronized Map<String,Object> addSchedule(@RequestHeader(value="Authorization",required=false) String auth,@RequestBody Map<String,Object> body){
        Security.admin(auth);String routeId=required(body,"routeId",50),busId=required(body,"busId",50);
        Map<String,Object> route=store.require("routes",routeId,"Route not found.");Map<String,Object> bus=client.get("bus",8083,"/internal/buses/"+busId);
        if(!Boolean.TRUE.equals(route.get("active"))||!Boolean.TRUE.equals(bus.get("active")))throw bad("Choose an active route and bus.");
        String dep=required(body,"departure",5),arr=required(body,"arrival",5);try{LocalTime.parse(dep);LocalTime.parse(arr);}catch(Exception e){throw bad("Use HH:mm time format.");}
        if(dep.equals(arr))throw bad("Departure and arrival must differ.");
        String id=id();Map<String,Object> schedule=obj("id",id,"routeId",routeId,"busId",busId,"departure",dep,"arrival",arr,"price",number(body,"price",1,50000),"active",true);store.put("schedules",id,schedule);return schedule;
    }
    @PutMapping("/api/admin/schedules/{id}") synchronized Map<String,Object> scheduleActive(@RequestHeader(value="Authorization",required=false) String auth,@PathVariable String id,@RequestBody Map<String,Object> body){
        Security.admin(auth);Map<String,Object> s=store.require("schedules",id,"Schedule not found.");s.put("active",Boolean.TRUE.equals(body.get("active")));store.put("schedules",id,s);return s;
    }
}

package com.busrise.bus;
import com.busrise.common.*;
import static com.busrise.common.Api.*;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;
import java.util.*;

@RestController
public class BusController {
    private final Store store;
    public BusController(Store store){this.store=store;}
    @PostConstruct void seed(){
        if(store.all("buses").isEmpty()){
            addSeed("bus1","Sri Venkateswara Travels","AP 16 TA 4512","AC Sleeper",36,"Charging point · Blankets · Live tracking");
            addSeed("bus2","Orange City Express","TS 09 UB 2180","AC Seater",40,"Charging point · Water bottle");
            addSeed("bus3","Coastal Connect","AP 39 TC 7733","Non AC Seater",44,"Luggage space · Reading light");
            addSeed("bus4","Deccan Nightliner","TS 08 UA 2274","AC Sleeper",32,"Charging point · Blankets");
            addSeed("bus5","Krishna Roadways","AP 16 TG 5517","AC Seater",40,"Charging point · Water bottle");
            addSeed("bus6","Coastal Connect","AP 39 TC 7734","Non AC Seater",44,"Luggage space · Reading light");
            addSeed("bus7","Deccan Nightliner","TS 08 UA 2275","AC Sleeper",32,"Charging point · Blankets");
            addSeed("bus8","Sri Venkateswara Travels","AP 16 TA 4513","AC Sleeper",36,"Charging point · Blankets");
        }
    }
    void addSeed(String id,String operator,String number,String type,int seats,String amenities){
        store.put("buses",id,obj("id",id,"operator",operator,"busNumber",number,"type",type,"seatCount",seats,"amenities",amenities,"active",true));
    }
    @GetMapping("/api/buses") Map<String,Object> list(){return obj("buses",store.all("buses").stream().filter(b->Boolean.TRUE.equals(b.get("active"))).toList());}
    @GetMapping("/internal/buses/{id}") Map<String,Object> internal(@RequestHeader(value="X-Internal-Key",required=false) String key,@PathVariable String id){Security.internal(key);return store.require("buses",id,"Bus not found.");}
    @GetMapping("/api/admin/buses") Map<String,Object> adminList(@RequestHeader(value="Authorization",required=false) String auth){Security.admin(auth);return obj("buses",store.all("buses"));}
    @PostMapping("/api/admin/buses") synchronized Map<String,Object> create(@RequestHeader(value="Authorization",required=false) String auth,@RequestBody Map<String,Object> body){
        Security.admin(auth);String id=id();Map<String,Object> bus=fields(body,id,number(body,"seatCount",12,60));
        if(store.all("buses").stream().anyMatch(b->str(b,"busNumber").equalsIgnoreCase(str(bus,"busNumber"))))throw conflict("This registration number already exists.");
        store.put("buses",id,bus);return bus;
    }
    @PutMapping("/api/admin/buses/{id}") synchronized Map<String,Object> update(@RequestHeader(value="Authorization",required=false) String auth,@PathVariable String id,@RequestBody Map<String,Object> body){
        Security.admin(auth);Map<String,Object> old=store.require("buses",id,"Bus not found.");
        Map<String,Object> bus=fields(body,id,((Number)old.get("seatCount")).intValue());
        if(store.all("buses").stream().anyMatch(b->!id.equals(b.get("id"))&&str(b,"busNumber").equalsIgnoreCase(str(bus,"busNumber"))))throw conflict("This registration number already exists.");
        store.put("buses",id,bus);return bus;
    }
    private Map<String,Object> fields(Map<String,Object> body,String id,int seats){
        String type=required(body,"type",40);if(!Set.of("AC Sleeper","AC Seater","Non AC Seater").contains(type))throw bad("Invalid bus type.");
        return obj("id",id,"operator",required(body,"operator",100),"busNumber",required(body,"busNumber",25),"type",type,"seatCount",seats,"amenities",str(body,"amenities"),"active",!Boolean.FALSE.equals(body.get("active")));
    }
}

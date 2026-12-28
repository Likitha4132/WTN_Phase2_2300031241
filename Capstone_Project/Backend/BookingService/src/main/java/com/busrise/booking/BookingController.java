package com.busrise.booking;
import com.busrise.common.*;
import static com.busrise.common.Api.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.time.*;
import java.util.*;

@RestController
public class BookingController {
    private final Store store;private final Client client;
    public BookingController(Store store,Client client){this.store=store;this.client=client;}
    private Set<Integer> occupied(String tripId){
        Set<Integer> set=new HashSet<>();
        for(Map<String,Object> b:store.all("bookings")){
            if(tripId.equals(b.get("tripId"))&&Set.of("CONFIRMED","PAYMENT_PENDING","REFUND_PENDING").contains(b.get("status")))
                for(Object n:(List<?>)b.get("seats"))set.add(((Number)n).intValue());
        } return set;
    }
    @GetMapping("/internal/availability") synchronized Map<String,Object> count(@RequestHeader(value="X-Internal-Key",required=false) String key,@RequestParam String tripId,@RequestParam int capacity){
        Security.internal(key);return obj("availableSeats",Math.max(0,capacity-occupied(tripId).size()));
    }
    @GetMapping("/api/bookings/seats/{tripId}") Map<String,Object> seats(@PathVariable String tripId){
        Map<String,Object> trip=client.get("route",8084,"/internal/trips/"+tripId);
        synchronized(this){return obj("trip",trip,"occupiedSeats",occupied(tripId).stream().sorted().toList());}
    }
    @PostMapping("/api/bookings") synchronized Map<String,Object> book(@RequestHeader(value="Authorization",required=false) String auth,@RequestBody Map<String,Object> body){
        Map<String,Object> user=Security.user(auth);String passengerId=str(user,"id");
        String requestId=required(body,"requestId",100);
        Optional<Map<String,Object>> existing=store.all("bookings").stream().filter(b->passengerId.equals(b.get("passengerId"))&&requestId.equals(b.get("requestId"))).findFirst();
        if(existing.isPresent()){
            Map<String,Object> b=existing.get();if("PAYMENT_PENDING".equals(b.get("status")))return finishPayment(b);return b;
        }
        String tripId=required(body,"tripId",100);
        Map<String,Object> trip=client.get("route",8084,"/internal/trips/"+tripId);
        int capacity=((Number)trip.get("seatCount")).intValue();Object requested=body.get("seats");
        if(!(requested instanceof List<?> items)||items.isEmpty()||items.size()>6)throw bad("Choose 1 to 6 seats.");
        Set<Integer> selected=new TreeSet<>();
        for(Object v:items){
            if(!(v instanceof Number n)||n.doubleValue()!=n.intValue()||n.intValue()<1||n.intValue()>capacity||!selected.add(n.intValue()))throw bad("Invalid or duplicate seat number.");
        }
        Set<Integer> occupied=occupied(tripId);if(selected.stream().anyMatch(occupied::contains))throw conflict("One or more seats were just booked. Please select other seats.");
        String name=required(body,"passengerName",80),phone=required(body,"phone",20);
        if(!phone.matches("[+0-9 ()-]{7,20}"))throw bad("Enter a valid phone number.");
        String method=required(body,"method",40);if(!Set.of("UPI","CARD","NET_BANKING","DEMO_DECLINE").contains(method))throw bad("Choose a valid payment method.");
        String id="BR"+Api.id().substring(0,10).toUpperCase();
        int total=((Number)trip.get("price")).intValue()*selected.size();
        Map<String,Object> b=obj("id",id,"requestId",requestId,"passengerId",passengerId,"passengerName",name,"email",user.get("email"),"phone",phone,"tripId",tripId,"trip",trip,"seats",new ArrayList<>(selected),"amount",total,"method",method,"status","PAYMENT_PENDING","createdAt",Instant.now().toString());
        store.put("bookings",id,b);
        return finishPayment(b);
    }
    private Map<String,Object> finishPayment(Map<String,Object> b){
        String id=str(b,"id");
        Map<String,Object> payment=client.post("payment",8086,"/internal/payments/pay",obj("bookingId",id,"amount",b.get("amount"),"method",b.get("method")));
        b.put("paymentId",payment.get("id"));b.put("status","PAID".equals(payment.get("status"))?"CONFIRMED":"PAYMENT_FAILED");store.put("bookings",id,b);
        if("CONFIRMED".equals(b.get("status")))notify(b,"CONFIRMED","Ticket confirmed","Your booking "+id+" is confirmed. Download your e-ticket from My bookings.");
        return b;
    }
    @GetMapping("/api/bookings") Map<String,Object> history(@RequestHeader(value="Authorization",required=false) String auth){
        String id=str(Security.user(auth),"id");return obj("bookings",store.all("bookings").stream().filter(b->id.equals(b.get("passengerId"))).sorted(Comparator.comparing((Map<String,Object> b)->str(b,"createdAt")).reversed()).toList());
    }
    @GetMapping("/api/bookings/{id}") Map<String,Object> details(@RequestHeader(value="Authorization",required=false) String auth,@PathVariable String id){return owned(auth,id);}
    @PostMapping("/api/bookings/{id}/retry") synchronized Map<String,Object> retry(@RequestHeader(value="Authorization",required=false) String auth,@PathVariable String id){
        Map<String,Object> b=owned(auth,id);if(!"PAYMENT_PENDING".equals(b.get("status")))throw bad("This booking is not awaiting payment.");return finishPayment(b);
    }
    @PostMapping("/api/bookings/{id}/cancel") synchronized Map<String,Object> cancel(@RequestHeader(value="Authorization",required=false) String auth,@PathVariable String id){
        Map<String,Object> b=owned(auth,id);String status=str(b,"status");
        if("CANCELLED".equals(status))return b;
        if(!Set.of("CONFIRMED","REFUND_PENDING").contains(status))throw bad("Only confirmed bookings can be cancelled.");
        @SuppressWarnings("unchecked") Map<String,Object> trip=(Map<String,Object>)b.get("trip");
        if(!"REFUND_PENDING".equals(status)&&!LocalDateTime.parse(str(trip,"date")+"T"+str(trip,"departure")).isAfter(LocalDateTime.now(ZoneId.of("Asia/Kolkata"))))throw bad("Cannot cancel after departure.");
        b.put("status","REFUND_PENDING");store.put("bookings",id,b);
        Map<String,Object> refund=client.post("payment",8086,"/internal/payments/refund",obj("bookingId",id));
        b.put("status","CANCELLED");b.put("refundAmount",refund.get("refundAmount"));b.put("refundId",refund.get("refundId"));b.put("cancelledAt",Instant.now().toString());store.put("bookings",id,b);
        notify(b,"CANCELLED","Ticket cancelled","Booking "+id+" was cancelled. Simulated refund: Rs. "+b.get("refundAmount")+".");return b;
    }
    @GetMapping("/api/bookings/{id}/ticket") ResponseEntity<byte[]> ticket(@RequestHeader(value="Authorization",required=false) String auth,@PathVariable String id){
        Map<String,Object> b=owned(auth,id);if(!"CONFIRMED".equals(b.get("status")))throw bad("Only confirmed tickets can be downloaded.");
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+id+".pdf\"").contentType(MediaType.APPLICATION_PDF).body(TicketPdf.create(b));
    }
    private Map<String,Object> owned(String auth,String id){
        String passenger=str(Security.user(auth),"id"); Map<String,Object> b=store.require("bookings",id,"Booking not found.");
        if(!passenger.equals(b.get("passengerId")))throw notFound("Booking not found.");return b;
    }
    private void notify(Map<String,Object> b,String event,String title,String message){
        try{client.post("notification",8087,"/internal/notifications",obj("eventId",str(b,"id")+"-"+event,"passengerId",b.get("passengerId"),"title",title,"message",message));}
        catch(ApiException e){System.err.println("Notification delivery deferred for "+b.get("id")+": "+e.getMessage());}
    }
}

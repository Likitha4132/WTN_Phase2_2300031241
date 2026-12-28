package com.busrise.payment;
import com.busrise.common.*;
import static com.busrise.common.Api.*;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController @RequestMapping("/internal/payments")
public class PaymentController {
    private final Store store;
    public PaymentController(Store store){this.store=store;}
    @PostMapping("/pay") synchronized Map<String,Object> pay(@RequestHeader(value="X-Internal-Key",required=false) String key,@RequestBody Map<String,Object> body){
        Security.internal(key);String bookingId=required(body,"bookingId",50),method=required(body,"method",40);int amount=number(body,"amount",1,300000);
        Optional<Map<String,Object>> existing=store.get("payments",bookingId);
        if(existing.isPresent()){
            Map<String,Object> p=existing.get();if(!Objects.equals(p.get("amount"),amount)||!method.equals(p.get("method")))throw conflict("Payment request does not match existing payment.");return p;
        }
        if(!Set.of("UPI","CARD","NET_BANKING","DEMO_DECLINE").contains(method))throw bad("Unsupported payment method.");
        Map<String,Object> p=obj("id","PAY-"+id().toUpperCase(),"bookingId",bookingId,"amount",amount,"method",method,"status",method.equals("DEMO_DECLINE")?"DECLINED":"PAID","createdAt",Instant.now().toString());
        store.put("payments",bookingId,p);return p;
    }
    @PostMapping("/refund") synchronized Map<String,Object> refund(@RequestHeader(value="X-Internal-Key",required=false) String key,@RequestBody Map<String,Object> body){
        Security.internal(key);String bookingId=required(body,"bookingId",50);Map<String,Object> p=store.require("payments",bookingId,"Payment not found.");
        if("REFUNDED".equals(p.get("status")))return p;
        if(!"PAID".equals(p.get("status")))throw bad("Only paid transactions can be refunded.");
        p.put("status","REFUNDED");p.put("refundId","REF-"+id().toUpperCase());p.put("refundAmount",p.get("amount"));p.put("refundedAt",Instant.now().toString());store.put("payments",bookingId,p);return p;
    }
}

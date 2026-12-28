package com.busrise.booking;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.io.ByteArrayOutputStream;

final class TicketPdf {
    private TicketPdf(){}
    private static String safe(Object value){return Objects.toString(value,"").replaceAll("[^\\x20-\\x7E]","?").replace("\\","\\\\").replace("(","\\(").replace(")","\\)");}
    private static void text(StringBuilder c,int x,int y,int size,Object value){
        c.append("BT /F1 ").append(size).append(" Tf ").append(x).append(" ").append(y).append(" Td (").append(safe(value)).append(") Tj ET\n");
    }
    static byte[] create(Map<String,Object> b){
        @SuppressWarnings("unchecked") Map<String,Object> t=(Map<String,Object>)b.get("trip");
        StringBuilder c=new StringBuilder("0.04 0.18 0.22 rg 32 675 548 86 re f\n1 1 1 rg\n");
        text(c,52,726,27,"BusRise | E-ticket");text(c,52,700,13,"CONFIRMED  /  "+b.get("id"));
        c.append("0.08 0.15 0.18 rg\n");
        text(c,52,640,23,t.get("from")+"  >  "+t.get("to"));
        text(c,52,611,12,"Departure: "+t.get("date")+" at "+t.get("departure")+" IST");
        text(c,52,591,12,"Arrival: "+t.get("arrivalDate")+" at "+t.get("arrival")+" IST");
        c.append("0.85 0.89 0.88 RG 52 573 m 560 573 l S\n");
        String[] lines={"Passenger: "+b.get("passengerName"),"Email: "+b.get("email"),"Phone: "+b.get("phone"),"Operator: "+t.get("operator"),"Bus: "+t.get("busNumber")+" / "+t.get("type"),"Seat number(s): "+b.get("seats"),"Total paid: Rs. "+b.get("amount"),"Payment reference: "+b.get("paymentId"),"Payment method: "+b.get("method")};
        int y=550;for(String line:lines){text(c,52,y,13,line);y-=26;}
        c.append("0.85 0.89 0.88 RG 52 296 m 560 296 l S\n");
        text(c,52,272,11,"Please arrive at your boarding point before departure.");
        text(c,52,253,11,"Academic demonstration: no real payment or travel entitlement.");
        byte[] content=c.toString().getBytes(StandardCharsets.US_ASCII);
        List<byte[]> objects=List.of(bytes("<< /Type /Catalog /Pages 2 0 R >>"),bytes("<< /Type /Pages /Kids [3 0 R] /Count 1 >>"),bytes("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>"),bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"),bytes("<< /Length "+content.length+" >>\nstream\n"+c+"endstream"));
        ByteArrayOutputStream out=new ByteArrayOutputStream();out.writeBytes(bytes("%PDF-1.4\n"));List<Integer> offsets=new ArrayList<>();
        for(int i=0;i<objects.size();i++){offsets.add(out.size());out.writeBytes(bytes((i+1)+" 0 obj\n"));out.writeBytes(objects.get(i));out.writeBytes(bytes("\nendobj\n"));}
        int xref=out.size();out.writeBytes(bytes("xref\n0 6\n0000000000 65535 f \n"));
        for(int offset:offsets)out.writeBytes(bytes(String.format(Locale.ROOT,"%010d 00000 n \n",offset)));
        out.writeBytes(bytes("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n"+xref+"\n%%EOF\n"));return out.toByteArray();
    }
    private static byte[] bytes(String s){return s.getBytes(StandardCharsets.US_ASCII);}
}

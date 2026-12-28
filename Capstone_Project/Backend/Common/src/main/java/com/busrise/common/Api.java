package com.busrise.common;

import java.time.LocalDate;
import java.util.*;
import org.springframework.http.HttpStatus;

public final class Api {
    private Api() {}
    public static Map<String,Object> obj(Object... pairs) {
        Map<String,Object> result = new LinkedHashMap<>();
        for (int i=0;i<pairs.length;i+=2) result.put((String)pairs[i],pairs[i+1]);
        return result;
    }
    public static String str(Map<String,Object> m,String key) { return Objects.toString(m.get(key),"").trim(); }
    public static String required(Map<String,Object> m,String key,int max) {
        String value=str(m,key);
        if(value.isBlank()||value.length()>max) throw bad(key+" is required (maximum "+max+" characters).");
        return value;
    }
    public static int number(Map<String,Object> m,String key,int min,int max) {
        try { int value=Integer.parseInt(str(m,key)); if(value<min||value>max) throw new NumberFormatException(); return value; }
        catch(NumberFormatException e) { throw bad(key+" must be between "+min+" and "+max+"."); }
    }
    public static LocalDate journeyDate(String date) {
        try { LocalDate d=LocalDate.parse(date); LocalDate today=LocalDate.now(java.time.ZoneId.of("Asia/Kolkata"));
            if(d.isBefore(today)||d.isAfter(today.plusDays(180))) throw bad("Choose a travel date within the next 180 days.");
            return d;
        } catch(java.time.format.DateTimeParseException e) { throw bad("Invalid travel date."); }
    }
    public static String id(){ return UUID.randomUUID().toString().replace("-","").substring(0,16); }
    public static ApiException bad(String message){ return new ApiException(400,message); }
    public static ApiException notFound(String message){ return new ApiException(404,message); }
    public static ApiException conflict(String message){ return new ApiException(409,message); }
    public static class ApiException extends RuntimeException {
        public final int status;
        public ApiException(int status,String message){ super(message); this.status=status; }
    }
}

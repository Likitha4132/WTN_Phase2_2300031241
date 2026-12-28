package com.busrise.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.*;

public final class Security {
    private static final ObjectMapper JSON=new ObjectMapper();
    private static final String SECRET=System.getenv().getOrDefault("BUS_SECRET","local-demo-change-this-key-52d91f491b97");
    private static final String INTERNAL=System.getenv().getOrDefault("BUS_INTERNAL_KEY","local-demo-internal-360bc18c4d39");
    private static final Base64.Encoder ENCODER=Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER=Base64.getUrlDecoder();
    private Security(){}
    public static String internalKey(){return INTERNAL;}
    public static void internal(String key){
        if(key==null||!MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8),INTERNAL.getBytes(StandardCharsets.UTF_8))) throw new Api.ApiException(403,"Internal service access only.");
    }
    private static byte[] sign(String value)throws Exception{
        Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
        return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
    }
    public static String token(Map<String,Object> account) {
        try {
            String header=ENCODER.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
            Map<String,Object> claims=Api.obj("id",account.get("id"),"name",account.get("name"),"email",account.get("email"),"role",account.get("role"),"exp",Instant.now().plusSeconds(86400).getEpochSecond());
            String body=header+"."+ENCODER.encodeToString(JSON.writeValueAsBytes(claims));
            return body+"."+ENCODER.encodeToString(sign(body));
        }catch(Exception e){throw new IllegalStateException("Unable to issue session",e);}
    }
    public static Map<String,Object> user(String authorization){
        try {
            if(authorization==null||!authorization.startsWith("Bearer "))throw new Exception();
            String[] p=authorization.substring(7).split("\\.");
            if(p.length!=3||!MessageDigest.isEqual(DECODER.decode(p[2]),sign(p[0]+"."+p[1])))throw new Exception();
            Map<String,Object> claims=JSON.readValue(DECODER.decode(p[1]),new TypeReference<>(){});
            if(((Number)claims.get("exp")).longValue()<=Instant.now().getEpochSecond())throw new Exception();
            return claims;
        }catch(Exception e){throw new Api.ApiException(401,"Please sign in to continue.");}
    }
    public static Map<String,Object> admin(String authorization){
        Map<String,Object> u=user(authorization);
        if(!"ADMIN".equals(u.get("role")))throw new Api.ApiException(403,"Administrator access is required.");
        return u;
    }
    public static String hashPassword(String password){
        byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
        return ENCODER.encodeToString(salt)+":"+ENCODER.encodeToString(derive(password,salt));
    }
    public static boolean verifyPassword(String password,String encoded){
        try {String[] p=encoded.split(":"); return MessageDigest.isEqual(DECODER.decode(p[1]),derive(password,DECODER.decode(p[0])));}
        catch(Exception e){return false;}
    }
    private static byte[] derive(String password,byte[] salt){
        try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(password.toCharArray(),salt,120000,256)).getEncoded();}
        catch(Exception e){throw new IllegalStateException("Password hashing unavailable",e);}
    }
}

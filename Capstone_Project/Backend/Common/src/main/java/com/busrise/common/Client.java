package com.busrise.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Component;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

@Component
public class Client {
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    private final ObjectMapper json;
    public Client(ObjectMapper json){this.json=json;}
    public static String query(String value){return URLEncoder.encode(value,StandardCharsets.UTF_8);}
    public static String base(String name,int port){return System.getenv().getOrDefault("BUS_"+name.toUpperCase()+"_URL","http://127.0.0.1:"+port);}
    public Map<String,Object> get(String service,int port,String path){return call("GET",service,port,path,null);}
    public Map<String,Object> post(String service,int port,String path,Map<String,Object> body){return call("POST",service,port,path,body);}
    private Map<String,Object> call(String method,String service,int port,String path,Map<String,Object> body){
        try{
            HttpRequest.Builder b=HttpRequest.newBuilder(URI.create(base(service,port)+path)).timeout(Duration.ofSeconds(12)).header("X-Internal-Key",Security.internalKey()).header("Content-Type","application/json");
            b.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
            HttpResponse<String> r=http.send(b.build(),HttpResponse.BodyHandlers.ofString());
            Map<String,Object> result=json.readValue(r.body(),new TypeReference<>(){});
            if(r.statusCode()>=400)throw new Api.ApiException(r.statusCode(),Api.str(result,"message"));
            return result;
        }catch(Api.ApiException e){throw e;}catch(Exception e){throw new Api.ApiException(503,service+" service is temporarily unavailable.");}
    }
}

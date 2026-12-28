package com.busrise.common;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class Store {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public Store(JdbcTemplate jdbc,ObjectMapper json) {
        this.jdbc=jdbc; this.json=json;
        jdbc.execute("CREATE TABLE IF NOT EXISTS records (collection VARCHAR(50) NOT NULL, item_id VARCHAR(200) NOT NULL, payload CLOB NOT NULL, PRIMARY KEY(collection,item_id))");
    }
    public List<Map<String,Object>> all(String collection) {
        return jdbc.query("SELECT payload FROM records WHERE collection=? ORDER BY item_id",(rs,n)->decode(rs.getString(1)),collection);
    }
    public Optional<Map<String,Object>> get(String collection,String id) {
        return jdbc.query("SELECT payload FROM records WHERE collection=? AND item_id=?",(rs,n)->decode(rs.getString(1)),collection,id).stream().findFirst();
    }
    public Map<String,Object> require(String collection,String id,String message) { return get(collection,id).orElseThrow(()->Api.notFound(message)); }
    public void put(String collection,String id,Map<String,Object> item) {
        try { jdbc.update("MERGE INTO records (collection,item_id,payload) KEY(collection,item_id) VALUES (?,?,?)",collection,id,json.writeValueAsString(item)); }
        catch(com.fasterxml.jackson.core.JsonProcessingException e){ throw new IllegalStateException("Cannot serialize record",e); }
    }
    public void delete(String collection,String id){ jdbc.update("DELETE FROM records WHERE collection=? AND item_id=?",collection,id); }
    private Map<String,Object> decode(String payload){
        try{return json.readValue(payload,new TypeReference<>(){});}catch(Exception e){throw new IllegalStateException("Invalid stored record",e);}
    }
}

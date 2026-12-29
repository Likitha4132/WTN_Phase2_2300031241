package com.wtn.lab;
 import org.junit.jupiter.api.*;import org.springframework.beans.factory.annotation.Autowired;import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;import org.springframework.boot.test.context.SpringBootTest;import org.springframework.test.context.ActiveProfiles;import org.springframework.test.web.servlet.MockMvc;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
 @SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("demo") class StudentApiTest{
 @Autowired MockMvc mvc;
 @Test void requestLifecycle()throws Exception{
 String out=mvc.perform(post("/students").contentType("application/json").content("{\"studentName\":\"Ananya\",\"department\":\"ECE\",\"email\":\"integration@example.test\",\"marks\":85}")).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
 long id=new com.fasterxml.jackson.databind.ObjectMapper().readTree(out).get("studentId").asLong();
 mvc.perform(get("/students/"+id)).andExpect(status().isOk()).andExpect(jsonPath("$.marks").value(85));
 mvc.perform(post("/students").contentType("application/json").content("{\"studentName\":\"\",\"email\":\"bad\",\"marks\":101}")).andExpect(status().isBadRequest());
 mvc.perform(delete("/students/"+id)).andExpect(status().isNoContent());
 mvc.perform(get("/students/"+id)).andExpect(status().isNotFound());
 }
 }

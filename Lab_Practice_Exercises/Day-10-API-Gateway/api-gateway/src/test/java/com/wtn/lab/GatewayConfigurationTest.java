package com.wtn.lab;
import org.junit.jupiter.api.Test;import java.util.Properties;import static org.junit.jupiter.api.Assertions.*;
class GatewayConfigurationTest {
 @Test void threeDiscoveryRoutesAreConfigured() throws Exception{
 Properties p=new Properties();try(var in=getClass().getResourceAsStream("/application.properties")){assertNotNull(in);p.load(in);}
 String[] names={"student-service","course-service","marks-service"};String[] resources={"students","courses","marks"};
 for(int i=0;i<3;i++){String k="spring.cloud.gateway.server.webflux.routes["+i+"]";assertEquals("lb://"+names[i],p.getProperty(k+".uri"));assertEquals("Path=/api/"+resources[i]+",/api/"+resources[i]+"/**",p.getProperty(k+".predicates[0]"));System.out.println(p.getProperty(k+".predicates[0]")+" -> "+p.getProperty(k+".uri"));}
 }
}

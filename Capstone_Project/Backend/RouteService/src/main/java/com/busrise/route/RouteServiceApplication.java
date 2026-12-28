package com.busrise.route;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication(scanBasePackages={"com.busrise.route","com.busrise.common"})
public class RouteServiceApplication {
    public static void main(String[] args) { SpringApplication.run(RouteServiceApplication.class, args); }
}

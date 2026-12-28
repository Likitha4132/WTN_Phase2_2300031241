package com.busrise.bus;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication(scanBasePackages={"com.busrise.bus","com.busrise.common"})
public class BusServiceApplication {
    public static void main(String[] args) { SpringApplication.run(BusServiceApplication.class, args); }
}

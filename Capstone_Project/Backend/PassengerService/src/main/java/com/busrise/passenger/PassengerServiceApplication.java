package com.busrise.passenger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication(scanBasePackages={"com.busrise.passenger","com.busrise.common"})
public class PassengerServiceApplication {
    public static void main(String[] args) { SpringApplication.run(PassengerServiceApplication.class, args); }
}

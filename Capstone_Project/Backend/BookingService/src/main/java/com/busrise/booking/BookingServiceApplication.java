package com.busrise.booking;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication(scanBasePackages={"com.busrise.booking","com.busrise.common"})
public class BookingServiceApplication {
    public static void main(String[] args) { SpringApplication.run(BookingServiceApplication.class, args); }
}

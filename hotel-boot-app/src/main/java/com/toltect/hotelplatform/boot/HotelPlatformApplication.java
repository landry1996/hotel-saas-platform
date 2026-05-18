package com.toltect.hotelplatform.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.toltect.hotelplatform")
@EnableJpaRepositories(basePackages = "com.toltect.hotelplatform")
@EntityScan(basePackages = "com.toltect.hotelplatform")
public class HotelPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(HotelPlatformApplication.class, args);
    }
}

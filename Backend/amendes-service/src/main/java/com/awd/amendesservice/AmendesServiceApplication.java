package com.awd.amendesservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class AmendesServiceApplication {
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(AmendesServiceApplication.class, args);
        Environment env = context.getEnvironment();

        System.out.println("=======================================================");
        System.out.println("URL POSTGRES : " + env.getProperty("spring.datasource.url"));
        System.out.println("PASSWORD POSTGRES : " + env.getProperty("spring.datasource.password"));
        System.out.println("=======================================================");
    }
}
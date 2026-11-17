package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import jakarta.annotation.PostConstruct;

@SpringBootApplication
public class RentalApplication {

    public static void main(String[] args) {

        ConfigurableApplicationContext context =
                SpringApplication.run(RentalApplication.class, args);
    }

    @PostConstruct
    public void initialize() {
        System.out.println("RentalApplication has been initialized successfully");
    }
}

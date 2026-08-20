package com.example.naukri;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NaukriAutomationApplication {
    public static void main(String[] args) {
        SpringApplication.run(NaukriAutomationApplication.class, args);
    }
}

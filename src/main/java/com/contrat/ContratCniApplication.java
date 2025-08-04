package com.contrat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ContratCniApplication {
    public static void main(String[] args) {
        SpringApplication.run(ContratCniApplication.class, args);
    }
} 
package com.nanova.language.meliya;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MeliyaBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(MeliyaBackendApplication.class, args);
    }
}

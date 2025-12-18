package com.example.gymyou;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GymyouApplication {

    public static void main(String[] args) {
        SpringApplication.run(GymyouApplication.class, args);
    }

}

package com.mickey.PaperPlaneReciever;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PaperPlaneReceiverApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaperPlaneReceiverApplication.class, args);
    }

}

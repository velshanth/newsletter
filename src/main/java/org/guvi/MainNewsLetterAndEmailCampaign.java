package org.guvi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MainNewsLetterAndEmailCampaign {
    public static void main(String[] args) {
        SpringApplication.run(MainNewsLetterAndEmailCampaign.class, args);
    }
}
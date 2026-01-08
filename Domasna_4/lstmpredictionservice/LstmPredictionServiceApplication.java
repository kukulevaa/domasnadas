package com.example.lstmpredictionservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class LstmPredictionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LstmPredictionServiceApplication.class, args);
        System.out.println("\n" +
                "╔═════════════════════════════════════════════════════════╗\n" +
                "║          LSTM Prediction Microservice Started!          ║\n" +
                "║         Listening on: http://localhost:8081             ║\n" +
                "║         H2 Console: http://localhost:8081/h2-console    ║\n" +
                "╚═════════════════════════════════════════════════════════╝\n");
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

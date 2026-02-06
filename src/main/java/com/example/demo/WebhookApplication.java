package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.example.demo.service.WebhookService;


@SpringBootApplication
public class WebhookApplication implements CommandLineRunner {

    private final WebhookService webhookService;

    public WebhookApplication(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    public static void main(String[] args) {
        SpringApplication.run(WebhookApplication.class, args);
    }

    @Override
    public void run(String... args) {
        webhookService.executeTask();
    }
}


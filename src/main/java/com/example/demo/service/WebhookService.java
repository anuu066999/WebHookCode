package com.example.demo.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.demo.model.SqlSubmissionRequest;
import com.example.demo.model.WebhookRequest;
import com.example.demo.model.WebhookResponse;

@Service
public class WebhookService {

    private final RestTemplate restTemplate;

    public WebhookService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void executeTask() {

        
        WebhookRequest request = new WebhookRequest();
        request.setName("John Doe");
        request.setRegNo("REG12347"); // Odd → Question 1
        request.setEmail("john@example.com");

        String generateUrl =
                "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        HttpHeaders genHeaders = new HttpHeaders();
        genHeaders.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<WebhookRequest> genEntity =
                new HttpEntity<>(request, genHeaders);

        ResponseEntity<WebhookResponse> genResponse =
                restTemplate.postForEntity(generateUrl, genEntity, WebhookResponse.class);

        WebhookResponse response = genResponse.getBody();

        if (response == null ||
            response.getWebhook() == null ||
            response.getAccessToken() == null) {

            throw new RuntimeException("Invalid webhook generation response");
        }

      
        System.out.println("Webhook URL: " + response.getWebhook());
        System.out.println("Token length: " + response.getAccessToken().length());

      
        String finalSqlQuery = solveSqlQuestion();

       
        submitSolution(
                response.getWebhook(),        
                response.getAccessToken(),    
                finalSqlQuery
        );
    }

    private String solveSqlQuestion() {

        return """
            SELECT
                d.department_name,
                COUNT(e.employee_id) AS employee_count
            FROM employees e
            JOIN departments d ON e.department_id = d.department_id
            GROUP BY d.department_name
            HAVING COUNT(e.employee_id) > 5;
        """;
    }

    private void submitSolution(String webhookUrl, String accessToken, String sql) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);


        SqlSubmissionRequest body = new SqlSubmissionRequest(sql);

        HttpEntity<SqlSubmissionRequest> entity =
                new HttpEntity<>(body, headers);

        restTemplate.postForEntity(webhookUrl, entity, String.class);
    }
}

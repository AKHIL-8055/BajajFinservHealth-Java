package com.example.BajajApplication.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.BajajApplication.model.WebhookResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class WebhookService {

    private static final String GENERATE_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;


    public WebhookResponse generateWebhook() throws Exception {
        String body = """
                {
                    "name": "Akhil Vulchi",
                    "regNo": "22BCE20538",
                    "email": "akhil.22bce20538@vitapstudent.ac.in"
                }
                """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(body, headers);

        System.out.println("Sending POST request to: " + GENERATE_URL);
        System.out.println("Request Body: " + body);

        ResponseEntity<WebhookResponse> response =
                restTemplate.exchange(GENERATE_URL, HttpMethod.POST, request, WebhookResponse.class);

        System.out.println("Response Status: " + response.getStatusCode());

        return response.getBody();
    }

    // STEP 2: Send final SQL with JWT in Authorization header
    public void sendFinalSql(String sqlQuery, String webhook, String token) throws Exception {
        Map<String, String> requestBody = Map.of("finalQuery", sqlQuery);
        String bodyJson = objectMapper.writeValueAsString(requestBody);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", token); // Direct token, no "Bearer" prefix

        HttpEntity<String> request = new HttpEntity<>(bodyJson, headers);

        System.out.println("Sending POST request to: " + webhook);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    webhook,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            System.out.println("Response Status: " + response.getStatusCode());
            if (response.getBody() != null) {
                System.out.println("Response Body: " + response.getBody());
            }
        } catch (Exception e) {
            System.err.println("Error sending SQL query: " + e.getMessage());
            System.err.println("Token used: " + token.substring(0, 50) + "...");
            throw e;
        }
    }
}


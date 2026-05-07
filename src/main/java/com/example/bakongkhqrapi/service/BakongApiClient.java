package com.example.bakongkhqrapi.service;

import com.example.bakongkhqrapi.config.BakongConfig;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class BakongApiClient {

    private final BakongConfig bakongConfig;
    private final RestTemplate restTemplate;

    public BakongApiClient(BakongConfig bakongConfig) {
        this.bakongConfig = bakongConfig;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Calls Bakong Open API to check if a specific MD5 hash represents a successful
     * payment.
     */
    public String verifyTransactionWithBakong(String md5Hash) {
        String url = bakongConfig.getOpenApiBaseUrl() + "/check_transaction_by_md5";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(bakongConfig.getOpenApiToken());

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("md5", md5Hash);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();

                Object rawResponseCode = body.get("responseCode");
                int responseCode = rawResponseCode != null ? Integer.parseInt(String.valueOf(rawResponseCode)) : -1;

                if (responseCode == 0) {
                    // SUCCESS: The money is in your account!
                    Map<String, Object> data = (Map<String, Object>) body.get("data");
                    if (data != null) {
                        return (String) data.get("fromAccountId"); // Return who actually paid
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Bakong API Error: " + e.getMessage());
        }

        return null; // Not paid yet, or not found
    }
}
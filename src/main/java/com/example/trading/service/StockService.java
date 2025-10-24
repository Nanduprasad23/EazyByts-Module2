package com.example.trading.service;





import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Random;

@Service
public class StockService {

    @Value("${finnhub.api.key}")
    private String finnhubApiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Random random = new Random();

    /**
     * Returns current stock price for given symbol.
     * If API key is TEST_API_KEY, returns random price for testing.
     */
    public double getStockPrice(String symbol) {
        // Check if placeholder API key
        if (finnhubApiKey == null || finnhubApiKey.equals("TEST_API_KEY")) {
            // Return a random price between 100 and 500
            return 100 + (400 * random.nextDouble());
        }

        // Real API call to Finnhub
        String url = UriComponentsBuilder.fromHttpUrl("https://finnhub.io/api/v1/quote")
                .queryParam("symbol", symbol)
                .queryParam("token", finnhubApiKey)
                .toUriString();

        try {
            String response = restTemplate.getForObject(url, String.class);
            if (response == null) throw new RuntimeException("Failed to fetch stock price");

            JsonNode jsonNode = objectMapper.readTree(response);
            return jsonNode.get("c").asDouble(); // 'c' = current price
        } catch (Exception e) {
            // If API fails, fallback to random price
            System.out.println("Finnhub API failed, using random price: " + e.getMessage());
            return 100 + (400 * random.nextDouble());
        }
    }
}

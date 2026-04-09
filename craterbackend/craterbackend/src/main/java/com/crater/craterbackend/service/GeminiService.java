package com.crater.craterbackend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class GeminiService {


    //openrouter-api
    @Value("${openrouter.api.key}")
    private String apiKey;

    private final String OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions";

    // Free model — no cost, unlimited usage on free tier
    private final String MODEL = "openai/gpt-oss-120b:free";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String getGeologicalReport(int craterCount, double avgConf, double peakConf, List<Double> scores) {
        try {
            String prompt = buildPrompt(craterCount, avgConf, peakConf, scores);


            String requestBody = """
                {
                  "model": "%s",
                  "messages": [
                    {
                      "role": "system",
                      "content": "You are a planetary geologist specializing in lunar science. Give concise, scientific geological reports in 4-5 sentences."
                    },
                    {
                      "role": "user",
                      "content": "%s"
                    }
                  ],
                  "max_tokens": 400,
                  "temperature": 0.7
                }
                """.formatted(MODEL, prompt.replace("\"", "\\\"").replace("\n", "\\n"));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("HTTP-Referer", "http://localhost:8080");
            headers.set("X-Title", "Moon Crater Detection");

            HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    OPENROUTER_URL, request, String.class
            );

            // Parse OpenRouter response (OpenAI format)
            JsonNode json = objectMapper.readTree(response.getBody());
            return json.get("choices").get(0)
                    .get("message").get("content").asText();

        } catch (Exception e) {
            return "Geological report unavailable: " + e.getMessage();
        }
    }

    private String buildPrompt(int count, double avg, double peak, List<Double> scores) {
        double min = scores.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        return String.format(
                "A YOLOv8 model analyzed a lunar surface image and detected %d craters. " +
                        "Confidence scores range from %.3f to %.3f with an average of %.3f. " +
                        "Write a concise scientific geological report covering: terrain type, estimated age, " +
                        "impact density, erosion state, and exploration recommendation. Keep it to 4-5 sentences.",
                count, min, peak, avg
        );
    }
}
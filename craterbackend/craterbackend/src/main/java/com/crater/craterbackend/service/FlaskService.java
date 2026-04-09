package com.crater.craterbackend.service;

import com.crater.craterbackend.model.DetectionResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class FlaskService {

    @Value("${flask.service.url}")
    private String flaskUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DetectionResult callFlask(MultipartFile image, double conf, double iou) throws Exception {

        // Build multipart request
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // Attach image bytes
        ByteArrayResource imageResource = new ByteArrayResource(image.getBytes()) {
            @Override
            public String getFilename() { return image.getOriginalFilename(); }
        };
        body.add("image", imageResource);
        body.add("conf",  String.valueOf(conf));
        body.add("iou",   String.valueOf(iou));

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

        // Call Flask /predict
        ResponseEntity<String> response = restTemplate.postForEntity(
            flaskUrl + "/predict", request, String.class
        );

        //json response from the flask
        JsonNode json = objectMapper.readTree(response.getBody());

        DetectionResult result = new DetectionResult();
        result.setCraterCount(json.get("craterCount").asInt());
        result.setAvgConfidence(json.get("avgConfidence").asDouble());
        result.setPeakConfidence(json.get("peakConfidence").asDouble());
        result.setAnnotatedImage(json.get("annotatedImage").asText());

        List<Double> scores = new ArrayList<>();
        json.get("scores").forEach(s -> scores.add(s.asDouble()));
        result.setScores(scores);

        return result;
    }
}

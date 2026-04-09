package com.crater.craterbackend.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Document(collection = "detection_history")
public class DetectionHistory {

    @Id
    private String id;

    private int craterCount;
    private double avgConfidence;
    private double peakConfidence;
    private List<Double> scores;
    private String geminiReport;
    private LocalDateTime detectedAt = LocalDateTime.now();
}

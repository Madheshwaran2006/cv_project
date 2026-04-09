package com.crater.craterbackend.model;

import lombok.Data;
import java.util.List;

@Data
public class DetectionResult {
    private int craterCount;
    private double avgConfidence;
    private double peakConfidence;
    private List<Double> scores;
    private String annotatedImage;   // base64 from Flask
    private String geminiReport;     // text from Gemini
}

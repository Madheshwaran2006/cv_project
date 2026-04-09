package com.crater.craterbackend.controller;

import com.crater.craterbackend.model.DetectionHistory;
import com.crater.craterbackend.model.DetectionResult;
import com.crater.craterbackend.repository.DetectionHistoryRepository;
import com.crater.craterbackend.service.FlaskService;
import com.crater.craterbackend.service.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CraterController {

    @Autowired private FlaskService    flaskService;
    @Autowired private GeminiService   geminiService;
    @Autowired private DetectionHistoryRepository historyRepo;


    @PostMapping("/detect")
    public ResponseEntity<?> detect(
        @RequestParam("image") MultipartFile image,
        @RequestParam(value = "conf", defaultValue = "0.90") double conf,
        @RequestParam(value = "iou",  defaultValue = "0.45") double iou
    ) {
        try {

            DetectionResult result = flaskService.callFlask(image, conf, iou);

            //gemini api object
            String report = geminiService.getGeologicalReport(
                result.getCraterCount(),
                result.getAvgConfidence(),
                result.getPeakConfidence(),
                result.getScores()
            );
            result.setGeminiReport(report);

            //  Save to MongoDB
            DetectionHistory history = new DetectionHistory();
            history.setCraterCount(result.getCraterCount());
            history.setAvgConfidence(result.getAvgConfidence());
            history.setPeakConfidence(result.getPeakConfidence());
            history.setScores(result.getScores());
            history.setGeminiReport(report);
            historyRepo.save(history);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Error: " + e.getMessage());
        }
    }

    // Get all past detections
    @GetMapping("/history")
    public ResponseEntity<List<DetectionHistory>> getHistory() {
        return ResponseEntity.ok(historyRepo.findAllByOrderByDetectedAtDesc());
    }

    //  Health check
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Spring Boot is running");
    }
}

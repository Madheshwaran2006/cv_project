package com.crater.craterbackend.repository;

import com.crater.craterbackend.model.DetectionHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetectionHistoryRepository extends MongoRepository<DetectionHistory, String> {
    List<DetectionHistory> findAllByOrderByDetectedAtDesc();
}

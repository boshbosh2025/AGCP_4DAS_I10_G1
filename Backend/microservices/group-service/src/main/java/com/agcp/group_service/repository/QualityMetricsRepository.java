package com.agcp.group_service.repository;

import com.agcp.group_service.model.QualityMetrics;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface QualityMetricsRepository extends MongoRepository<QualityMetrics, String> {

    boolean existsByEventId(String eventId);     // idempotence

    List<QualityMetrics> findByRequestId(String requestId);
}
package com.agcp.group_service.repository;

import com.agcp.group_service.model.GroupingRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface GroupingRequestRepository extends MongoRepository<GroupingRequest, String> {

    List<GroupingRequest> findByProjectId(String projectId);
}
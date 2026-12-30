package com.agcp.group_service.repository;

import com.agcp.group_service.model.Project;
import org.springframework.data.mongodb.repository.MongoRepository;

// Acces a la collection "projects".
// MongoRepository fournit deja : save, findById, findAll, existsById, deleteById...
public interface ProjectRepository extends MongoRepository<Project, String> {
}
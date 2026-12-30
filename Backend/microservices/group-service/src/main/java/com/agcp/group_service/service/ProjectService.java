package com.agcp.group_service.service;

import com.agcp.group_service.dto.ProjectRequest;
import com.agcp.group_service.exception.BusinessRuleException;
import com.agcp.group_service.exception.ResourceNotFoundException;
import com.agcp.group_service.model.Project;
import com.agcp.group_service.repository.GroupRepository;
import com.agcp.group_service.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

// Logique metier des projets
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final GroupRepository groupRepository;

    public ProjectService(ProjectRepository projectRepository, GroupRepository groupRepository) {
        this.projectRepository = projectRepository;
        this.groupRepository = groupRepository;
    }

    public List<Project> findAll() {
        return projectRepository.findAll();
    }

    public Project findById(String id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet " + id + " introuvable"));
    }

    public Project create(ProjectRequest request) {
        Project project = new Project();
        copy(request, project);
        project.setCreatedAt(Instant.now());
        return projectRepository.save(project);
    }

    public Project update(String id, ProjectRequest request) {
        Project project = findById(id);          // 404 si le projet n'existe pas
        copy(request, project);
        return projectRepository.save(project);
    }

    public void delete(String id) {
        findById(id);                            // 404 si le projet n'existe pas
        // Regle 2 : impossible de supprimer un projet qui a encore des groupes
        if (groupRepository.existsByProjectId(id)) {
            throw new BusinessRuleException("Impossible de supprimer le projet " + id + " : il contient des groupes");
        }
        projectRepository.deleteById(id);
    }

    private void copy(ProjectRequest request, Project project) {
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setTeacherId(request.teacherId());
        project.setDeadline(request.deadline());   // Regle 1 : verifiee par @FutureOrPresent dans le DTO
    }
}
package com.agcp.group_service.service;

import com.agcp.group_service.client.MlClusteringClient;
import com.agcp.group_service.client.MlClusteringDtos;
import com.agcp.group_service.dto.GroupingRequestCreate;
import com.agcp.group_service.dto.GroupingResponse;
import com.agcp.group_service.dto.StudentProfileRequest;
import com.agcp.group_service.exception.BusinessRuleException;
import com.agcp.group_service.exception.ResourceNotFoundException;
import com.agcp.group_service.model.Group;
import com.agcp.group_service.model.GroupMember;
import com.agcp.group_service.model.GroupStatus;
import com.agcp.group_service.model.GroupingRequest;
import com.agcp.group_service.model.RequestStatus;
import com.agcp.group_service.repository.GroupRepository;
import com.agcp.group_service.repository.GroupingRequestRepository;
import com.agcp.group_service.repository.ProjectRepository;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class GroupingService {

    private static final Logger log = LoggerFactory.getLogger(GroupingService.class);

    private final GroupingRequestRepository groupingRequestRepository;
    private final GroupRepository groupRepository;
    private final ProjectRepository projectRepository;
    private final MlClusteringClient mlClient;

    public GroupingService(GroupingRequestRepository groupingRequestRepository,
                           GroupRepository groupRepository,
                           ProjectRepository projectRepository,
                           MlClusteringClient mlClient) {
        this.groupingRequestRepository = groupingRequestRepository;
        this.groupRepository = groupRepository;
        this.projectRepository = projectRepository;
        this.mlClient = mlClient;
    }

    // POST /api/grouping-requests : MS3 demande a MS4 (synchrone, Feign par nom Eureka) de former les groupes
    public GroupingResponse create(GroupingRequestCreate request) {
        // Regle : le projet doit exister
        if (!projectRepository.existsById(request.projectId())) {
            throw new ResourceNotFoundException("Projet introuvable : " + request.projectId());
        }

        // Regle : pas d'etudiant en double dans la demande
        Set<String> ids = new HashSet<>();
        for (StudentProfileRequest s : request.students()) {
            if (!ids.add(s.studentId())) {
                throw new BusinessRuleException("Etudiant en double dans la demande : " + s.studentId());
            }
        }

        // Regle : un etudiant ne peut pas etre deja dans un groupe de ce projet
        for (Group existing : groupRepository.findByProjectId(request.projectId())) {
            for (GroupMember m : existing.getMembers()) {
                if (ids.contains(m.getStudentId())) {
                    throw new BusinessRuleException("L'etudiant " + m.getStudentId()
                            + " est deja dans le groupe '" + existing.getName() + "' de ce projet");
                }
            }
        }

        // 1) Enregistrer la demande en PENDING
        GroupingRequest grouping = new GroupingRequest();
        grouping.setProjectId(request.projectId());
        grouping.setGroupSize(request.groupSize());
        grouping.setStrategy(request.strategy());
        grouping.setStatus(RequestStatus.PENDING);
        grouping.setCreatedAt(Instant.now());
        grouping = groupingRequestRepository.save(grouping);

        // 2) Appeler MS4 (synchrone)
        List<MlClusteringDtos.Student> students = request.students().stream()
                .map(s -> new MlClusteringDtos.Student(s.studentId(), s.features()))
                .toList();

        MlClusteringDtos.Result result;
        try {
            result = mlClient.cluster(new MlClusteringDtos.Request(
                    request.groupSize(), request.strategy().name(), students, grouping.getId()));
        } catch (FeignException ex) {
            // MS4 indisponible ou erreur -> demande en FAILED, puis FeignErrorHandler renvoie 503/4xx
            grouping.setStatus(RequestStatus.FAILED);
            grouping.setErrorMessage(ex.getMessage());
            groupingRequestRepository.save(grouping);
            log.error("Echec de l'appel a ml-clustering-service pour la demande {} : {}", grouping.getId(), ex.getMessage());
            throw ex;
        }

        // 3) Creer les groupes PROPOSED a partir de la reponse de MS4
        String suffix = grouping.getId().substring(grouping.getId().length() - 4);
        List<Group> created = new ArrayList<>();
        List<String> groupIds = new ArrayList<>();
        int number = 1;
        for (MlClusteringDtos.ProposedGroup proposed : result.groups()) {
            Group group = new Group();
            group.setProjectId(request.projectId());
            group.setRequestId(grouping.getId());
            group.setName("Groupe " + number + " (" + suffix + ")");
            group.setStatus(GroupStatus.PROPOSED);
            group.setQualityScore(proposed.quality() != null ? proposed.quality().score() : null);
            List<GroupMember> members = new ArrayList<>();
            for (String studentId : proposed.members()) {
                GroupMember member = new GroupMember();
                member.setStudentId(studentId);
                member.setRole("MEMBER");
                members.add(member);
            }
            group.setMembers(members);
            group.setCreatedAt(Instant.now());
            Group saved = groupRepository.save(group);
            created.add(saved);
            groupIds.add(saved.getId());
            number++;
        }

        // 4) Demande COMPLETED
        grouping.setStatus(RequestStatus.COMPLETED);
        grouping.setMlRunId(result.runId());
        grouping.setGlobalScore(result.globalScore());
        grouping.setGroupIds(groupIds);
        grouping = groupingRequestRepository.save(grouping);

        log.info("Demande {} terminee : {} groupes proposes par MS4 (run {}, score global {})",
                grouping.getId(), created.size(), result.runId(), result.globalScore());
        return new GroupingResponse(grouping, created);
    }

    // GET /api/grouping-requests/{id}
    public GroupingRequest findById(String id) {
        return groupingRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande de constitution introuvable : " + id));
    }

    // GET /api/grouping-requests?projectId=...
    public List<GroupingRequest> findAll(String projectId) {
        if (projectId != null && !projectId.isBlank()) {
            return groupingRequestRepository.findByProjectId(projectId);
        }
        return groupingRequestRepository.findAll();
    }
}
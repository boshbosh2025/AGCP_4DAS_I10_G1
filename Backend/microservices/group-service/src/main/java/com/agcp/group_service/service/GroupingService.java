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
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Constitution automatique des groupes : MS3 appelle MS4 (synchrone, OpenFeign via Eureka)
@Service
public class GroupingService {

    private static final Logger log = LoggerFactory.getLogger(GroupingService.class);

    private final GroupingRequestRepository requestRepository;
    private final GroupRepository groupRepository;
    private final ProjectService projectService;
    private final MlClusteringClient mlClient;

    public GroupingService(GroupingRequestRepository requestRepository, GroupRepository groupRepository,
                           ProjectService projectService, MlClusteringClient mlClient) {
        this.requestRepository = requestRepository;
        this.groupRepository = groupRepository;
        this.projectService = projectService;
        this.mlClient = mlClient;
    }

    public GroupingResponse create(GroupingRequestCreate request) {
        // 404 si le projet n'existe pas
        projectService.findById(request.projectId());

        // Regles metier avant d'appeler MS4 : pas de doublon, pas d'etudiant deja dans un groupe du projet
        Set<String> alreadyGrouped = new HashSet<>();
        groupRepository.findByProjectId(request.projectId())
                .forEach(g -> g.getMembers().forEach(m -> alreadyGrouped.add(m.getStudentId())));
        Set<String> seen = new HashSet<>();
        for (StudentProfileRequest s : request.students()) {
            if (!seen.add(s.studentId())) {
                throw new BusinessRuleException("L'etudiant " + s.studentId() + " apparait deux fois");
            }
            if (alreadyGrouped.contains(s.studentId())) {
                throw new BusinessRuleException("L'etudiant " + s.studentId() + " est deja dans un groupe de ce projet");
            }
        }

        // 1. Enregistrer la demande (PENDING)
        GroupingRequest grouping = new GroupingRequest();
        grouping.setProjectId(request.projectId());
        grouping.setGroupSize(request.groupSize());
        grouping.setStrategy(request.strategy());
        grouping.setStatus(RequestStatus.PENDING);
        grouping.setCreatedAt(Instant.now());
        grouping = requestRepository.save(grouping);

        // 2. Appel SYNCHRONE de MS4 : on attend la reponse
        List<MlClusteringDtos.Student> students = request.students().stream()
                .map(s -> new MlClusteringDtos.Student(s.studentId(), s.features()))
                .toList();
        MlClusteringDtos.Result result;
        try {
            result = mlClient.cluster(new MlClusteringDtos.Request(
                    request.groupSize(), request.strategy().name(), students));
        } catch (FeignException e) {
            // MS4 indisponible ou demande refusee : on garde une trace, puis FeignErrorHandler renvoie 503 / 4xx
            grouping.setStatus(RequestStatus.FAILED);
            grouping.setErrorMessage(e.getMessage());
            requestRepository.save(grouping);
            throw e;
        }

        // 3. Creer les groupes PROPOSED a partir du resultat de MS4
        String suffix = grouping.getId().substring(grouping.getId().length() - 4);
        List<Group> created = new ArrayList<>();
        for (MlClusteringDtos.ProposedGroup proposed : result.groups()) {
            Group group = new Group();
            group.setProjectId(request.projectId());
            group.setRequestId(grouping.getId());
            group.setName(proposed.name() + " (" + suffix + ")");   // ex : "Groupe 1 (3f2a)"
            group.setStatus(GroupStatus.PROPOSED);
            group.setQualityScore(proposed.quality().score());
            List<GroupMember> members = new ArrayList<>();
            proposed.members().forEach(id -> members.add(new GroupMember(id, "MEMBER")));
            group.setMembers(members);
            group.setCreatedAt(Instant.now());
            created.add(groupRepository.save(group));
        }

        // 4. Mettre a jour la demande (COMPLETED)
        grouping.setStatus(RequestStatus.COMPLETED);
        grouping.setMlRunId(result.runId());
        grouping.setGlobalScore(result.globalScore());
        grouping.setGroupIds(created.stream().map(Group::getId).toList());
        grouping = requestRepository.save(grouping);

        log.info("Demande {} : {} groupes crees par MS4 (run {}, score global {})",
                grouping.getId(), created.size(), result.runId(), result.globalScore());
        return new GroupingResponse(grouping, created);
    }

    public GroupingRequest findById(String id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande " + id + " introuvable"));
    }

    public List<GroupingRequest> findAll(String projectId) {
        return (projectId == null) ? requestRepository.findAll() : requestRepository.findByProjectId(projectId);
    }
}
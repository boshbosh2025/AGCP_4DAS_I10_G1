package com.agcp.group_service.service;

import com.agcp.group_service.dto.GroupRequest;
import com.agcp.group_service.dto.GroupUpdateRequest;
import com.agcp.group_service.dto.MemberRequest;
import com.agcp.group_service.dto.MembersRequest;
import com.agcp.group_service.exception.BusinessRuleException;
import com.agcp.group_service.exception.ResourceNotFoundException;
import com.agcp.group_service.messaging.GroupEventPublisher;
import com.agcp.group_service.model.Group;
import com.agcp.group_service.model.GroupMember;
import com.agcp.group_service.model.GroupStatus;
import com.agcp.group_service.repository.GroupRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Logique metier des groupes : c'est ici que se trouvent les regles
@Service
public class GroupService {

    public static final int MAX_MEMBERS = 10;              // Regle 5
    public static final int MIN_MEMBERS_TO_VALIDATE = 2;   // Regle 7

    private final GroupRepository groupRepository;
    private final ProjectService projectService;
    private final GroupEventPublisher eventPublisher;      // RabbitMQ

    public GroupService(GroupRepository groupRepository, ProjectService projectService,
                        GroupEventPublisher eventPublisher) {
        this.groupRepository = groupRepository;
        this.projectService = projectService;
        this.eventPublisher = eventPublisher;
    }

    // ---------- lecture ----------

    public List<Group> findAll() {
        return groupRepository.findAll();
    }

    public List<Group> findByProject(String projectId) {
        projectService.findById(projectId);   // 404 si le projet n'existe pas
        return groupRepository.findByProjectId(projectId);
    }

    public Group findById(String id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Groupe " + id + " introuvable"));
    }

    // ---------- ecriture ----------

    public Group create(GroupRequest request) {
        // Regle 3 : le groupe doit appartenir a un projet existant (404 sinon)
        projectService.findById(request.projectId());

        // Regle 4 : pas deux groupes avec le meme nom dans un projet
        if (groupRepository.existsByProjectIdAndName(request.projectId(), request.name())) {
            throw new BusinessRuleException("Un groupe nomme '" + request.name() + "' existe deja dans ce projet");
        }

        Group group = new Group();
        group.setProjectId(request.projectId());
        group.setName(request.name());
        group.setStatus(GroupStatus.PROPOSED);
        group.setCreatedAt(Instant.now());
        // Regles 5 et 6 : verifiees dans checkMembers
        group.setMembers(checkMembers(request.projectId(), null, request.members()));
        return groupRepository.save(group);
    }

    public Group update(String id, GroupUpdateRequest request) {
        Group group = findById(id);
        ensureNotValidated(group);   // Regle 8

        // Regle 4 : le nouveau nom ne doit pas etre pris par un AUTRE groupe du projet
        if (groupRepository.existsByProjectIdAndNameAndIdNot(group.getProjectId(), request.name(), id)) {
            throw new BusinessRuleException("Un groupe nomme '" + request.name() + "' existe deja dans ce projet");
        }
        group.setName(request.name());
        return groupRepository.save(group);
    }

    public Group updateMembers(String id, MembersRequest request) {
        Group group = findById(id);
        ensureNotValidated(group);   // Regle 8
        group.setMembers(checkMembers(group.getProjectId(), id, request.members()));
        return groupRepository.save(group);
    }

    public Group validate(String id) {
        Group group = findById(id);
        if (group.getStatus() == GroupStatus.VALIDATED) {
            throw new BusinessRuleException("Le groupe " + id + " est deja valide");
        }
        // Regle 7 : au moins 2 membres pour valider
        if (group.getMembers().size() < MIN_MEMBERS_TO_VALIDATE) {
            throw new BusinessRuleException("Un groupe doit avoir au moins " + MIN_MEMBERS_TO_VALIDATE
                    + " membres pour etre valide");
        }
        group.setStatus(GroupStatus.VALIDATED);
        Group saved = groupRepository.save(group);

        // Communication asynchrone : publier l'evenement APRES l'enregistrement.
        // La reponse 200 n'attend pas que les consommateurs (gamification...) aient traite l'evenement.
        eventPublisher.publishGroupValidated(saved);
        return saved;
    }

    public void delete(String id) {
        Group group = findById(id);
        ensureNotValidated(group);   // Regle 8
        groupRepository.deleteById(id);
    }

    // ---------- regles internes ----------

    // Regle 8 : un groupe valide est verrouille
    private void ensureNotValidated(Group group) {
        if (group.getStatus() == GroupStatus.VALIDATED) {
            throw new BusinessRuleException("Le groupe " + group.getId() + " est valide : il ne peut plus etre modifie");
        }
    }

    // Regles 5 et 6 : verifie la liste des membres et la transforme en GroupMember
    private List<GroupMember> checkMembers(String projectId, String currentGroupId, List<MemberRequest> requested) {
        List<GroupMember> members = new ArrayList<>();
        if (requested == null || requested.isEmpty()) {
            return members;
        }

        // Regle 5 : 10 membres maximum
        if (requested.size() > MAX_MEMBERS) {
            throw new BusinessRuleException("Un groupe ne peut pas avoir plus de " + MAX_MEMBERS + " membres");
        }

        // Etudiants deja places dans les AUTRES groupes du meme projet
        Set<String> takenByOtherGroups = new HashSet<>();
        for (Group other : groupRepository.findByProjectId(projectId)) {
            if (!other.getId().equals(currentGroupId)) {
                other.getMembers().forEach(m -> takenByOtherGroups.add(m.getStudentId()));
            }
        }

        Set<String> seen = new HashSet<>();
        for (MemberRequest m : requested) {
            // Regle 5 : pas deux fois le meme etudiant dans la liste
            if (!seen.add(m.studentId())) {
                throw new BusinessRuleException("L'etudiant " + m.studentId() + " apparait deux fois dans le groupe");
            }
            // Regle 6 : un etudiant ne peut etre que dans un seul groupe par projet
            if (takenByOtherGroups.contains(m.studentId())) {
                throw new BusinessRuleException("L'etudiant " + m.studentId() + " est deja dans un autre groupe de ce projet");
            }
            String role = (m.role() == null || m.role().isBlank()) ? "MEMBER" : m.role().toUpperCase();
            members.add(new GroupMember(m.studentId(), role));
        }
        return members;
    }
}
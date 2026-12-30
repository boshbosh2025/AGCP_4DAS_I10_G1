package com.agcp.group_service.repository;

import com.agcp.group_service.model.Group;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

// Acces a la collection "groups".
// Spring genere la requete MongoDB a partir du NOM de la methode.
public interface GroupRepository extends MongoRepository<Group, String> {

    // Tous les groupes d'un projet : GET /api/groups?projectId=...
    List<Group> findByProjectId(String projectId);

    // Regle 2 : un projet a-t-il des groupes ? (interdit de le supprimer)
    boolean existsByProjectId(String projectId);

    // Regle 4 : ce nom est-il deja pris dans ce projet ? (a la creation)
    boolean existsByProjectIdAndName(String projectId, String name);

    // Regle 4 : ce nom est-il pris par UN AUTRE groupe du projet ? (au renommage)
    boolean existsByProjectIdAndNameAndIdNot(String projectId, String name, String id);
}
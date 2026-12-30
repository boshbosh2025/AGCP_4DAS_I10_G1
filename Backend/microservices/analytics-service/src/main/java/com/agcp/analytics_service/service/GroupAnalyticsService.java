
package com.agcp.analytics_service.service;

import com.agcp.analytics_service.entity.GroupAnalytics;
import com.agcp.analytics_service.repository.GroupAnalyticsRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GroupAnalyticsService {

    private final GroupAnalyticsRepository repository;

    public GroupAnalyticsService(GroupAnalyticsRepository repository) {
        this.repository = repository;
    }

    // CREATE
    public GroupAnalytics create(GroupAnalytics analyse) {
        validate(analyse);
        analyse.setId(null);
        return repository.save(analyse);
    }

    // READ ALL
    public List<GroupAnalytics> getAll() {
        return repository.findAll();
    }

    // READ BY ID

    public GroupAnalytics getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new java.util.NoSuchElementException(
                                "Aucune analyse disponible pour l'identifiant : " + id
                        ));
    }

    // UPDATE
    public GroupAnalytics update(Long id, GroupAnalytics analyse) {
        GroupAnalytics existing = getById(id);
        validate(analyse);

        existing.setGroupId(analyse.getGroupId());
        existing.setMemberCount(analyse.getMemberCount());
        existing.setAverageScore(analyse.getAverageScore());
        existing.setParticipationRate(analyse.getParticipationRate());
        existing.setCompletedTasks(analyse.getCompletedTasks());

        return repository.save(existing);
    }

    // DELETE
    public void delete(Long id) {
        GroupAnalytics existing = getById(id);
        repository.delete(existing);
    }

    // BUSINESS RULES
    private void validate(GroupAnalytics analyse) {
        if (analyse.getGroupId() == null) {
            throw new IllegalArgumentException("L'identifiant du groupe est obligatoire");
        }

        if (analyse.getMemberCount() == null || analyse.getMemberCount() < 0) {
            throw new IllegalArgumentException("Le nombre de membres doit etre positif ou nul");
        }

        if (analyse.getAverageScore() == null ||
                !Double.isFinite(analyse.getAverageScore()) ||
                analyse.getAverageScore() < 0 ||
                analyse.getAverageScore() > 20) {
            throw new IllegalArgumentException("Le score moyen doit etre entre 0 et 20");
        }

        if (analyse.getParticipationRate() == null ||
                !Double.isFinite(analyse.getParticipationRate()) ||
                analyse.getParticipationRate() < 0 ||
                analyse.getParticipationRate() > 100) {
            throw new IllegalArgumentException("Le taux de participation doit etre entre 0 et 100");
        }

        if (analyse.getCompletedTasks() == null || analyse.getCompletedTasks() < 0) {
            throw new IllegalArgumentException("Le nombre de taches terminees doit etre positif ou nul");
        }
    }
}

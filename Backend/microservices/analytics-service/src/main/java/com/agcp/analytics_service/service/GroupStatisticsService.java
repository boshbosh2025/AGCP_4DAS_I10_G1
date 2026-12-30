
package com.agcp.analytics_service.service;

import com.agcp.analytics_service.client.GroupClient;
import com.agcp.analytics_service.dto.GroupInfoDTO;
import com.agcp.analytics_service.dto.GroupStatisticsDTO;
import feign.FeignException;
import org.springframework.cloud.client.loadbalancer.Response;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class GroupStatisticsService {

    private final GroupClient groupClient;

    public GroupStatisticsService(GroupClient groupClient) {
        this.groupClient = groupClient;
    }

    public GroupStatisticsDTO calculateStatistics() {

        // Recuperer les groupes de MS3 via OpenFeign
        List<GroupInfoDTO> groups;

        try {
            groups = groupClient.getAllGroups();
        } catch (FeignException e) {
            // MS3 indisponible ou erreur HTTP dans MS3
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Impossible de recuperer les groupes depuis MS3",
                    e
            );
        }

        // Nombre total de groupes
        int totalGroups = groups.size();

        // Nombre total de membres
        int totalMembers = groups.stream()
                .mapToInt(group -> group.getMembers() == null
                        ? 0 : group.getMembers().size())
                .sum();

        // Nombre de groupes valides
        int validatedGroups = (int) groups.stream()
                .filter(group -> "VALIDATED".equals(group.getStatus()))
                .count();

        // Moyenne des scores de qualite disponibles
        double average = groups.stream()
                .filter(group -> group.getQualityScore() != null)
                .mapToDouble(GroupInfoDTO::getQualityScore)
                .average()
                .orElse(Double.NaN);

        Double averageQualityScore =
                Double.isNaN(average) ? null : average;

        return new GroupStatisticsDTO(
                totalGroups,
                totalMembers,
                validatedGroups,
                averageQualityScore
        );
    }
}

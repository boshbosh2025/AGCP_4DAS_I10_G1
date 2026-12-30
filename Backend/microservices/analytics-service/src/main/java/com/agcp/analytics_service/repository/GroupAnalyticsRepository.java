
package com.agcp.analytics_service.repository;

import com.agcp.analytics_service.entity.GroupAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupAnalyticsRepository
        extends JpaRepository<GroupAnalytics, Long> {
}

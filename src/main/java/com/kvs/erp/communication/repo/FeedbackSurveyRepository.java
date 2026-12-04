package com.kvs.erp.communication.repo;

import com.kvs.erp.communication.entity.FeedbackSurvey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FeedbackSurveyRepository extends JpaRepository<FeedbackSurvey, UUID> {

    List<FeedbackSurvey> findByTenantIdAndIsActiveTrue(String tenantId);
}

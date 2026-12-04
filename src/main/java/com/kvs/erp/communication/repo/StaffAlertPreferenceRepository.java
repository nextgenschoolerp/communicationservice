package com.kvs.erp.communication.repo;

import com.kvs.erp.communication.entity.StaffAlertPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StaffAlertPreferenceRepository extends JpaRepository<StaffAlertPreference, UUID> {

    Optional<StaffAlertPreference> findByTenantIdAndUserId(String tenantId, String userId);
}

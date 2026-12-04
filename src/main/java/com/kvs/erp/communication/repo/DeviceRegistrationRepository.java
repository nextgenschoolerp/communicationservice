package com.kvs.erp.communication.repo;

import com.kvs.erp.communication.entity.DeviceRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceRegistrationRepository extends JpaRepository<DeviceRegistration, UUID> {

    List<DeviceRegistration> findByUserIdAndIsActiveTrue(String userId);

    Optional<DeviceRegistration> findByUserIdAndDeviceToken(String userId, String deviceToken);
}

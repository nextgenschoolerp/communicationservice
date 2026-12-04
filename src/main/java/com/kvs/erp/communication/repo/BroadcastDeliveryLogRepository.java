package com.kvs.erp.communication.repo;

import com.kvs.erp.communication.entity.BroadcastDeliveryLog;
import com.kvs.erp.communication.enums.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BroadcastDeliveryLogRepository extends JpaRepository<BroadcastDeliveryLog, UUID> {

    List<BroadcastDeliveryLog> findByBroadcastId(UUID broadcastId);

    @org.springframework.data.jpa.repository.Query("select l.deliveryStatus, count(l) from BroadcastDeliveryLog l where l.broadcastId = :id group by l.deliveryStatus")
    List<Object[]> countByStatus(@org.springframework.data.repository.query.Param("id") UUID broadcastId);

    List<BroadcastDeliveryLog> findByBroadcastIdAndDeliveryStatus(UUID broadcastId, DeliveryStatus status);
}

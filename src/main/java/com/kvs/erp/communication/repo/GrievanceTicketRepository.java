package com.kvs.erp.communication.repo;

import com.kvs.erp.communication.entity.GrievanceTicket;
import com.kvs.erp.communication.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GrievanceTicketRepository extends JpaRepository<GrievanceTicket, UUID> {

    List<GrievanceTicket> findByTenantIdAndStatus(String tenantId, TicketStatus status);

    List<GrievanceTicket> findByTenantIdAndParentUserIdOrderByCreatedAtDesc(String tenantId, String parentUserId);

    List<GrievanceTicket> findByTenantIdOrderByCreatedAtDesc(String tenantId);
}

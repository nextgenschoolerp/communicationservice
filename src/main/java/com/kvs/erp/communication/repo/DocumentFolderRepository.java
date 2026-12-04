package com.kvs.erp.communication.repo;

import com.kvs.erp.communication.entity.DocumentFolder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentFolderRepository extends JpaRepository<DocumentFolder, UUID> {

    List<DocumentFolder> findByTenantIdOrderBySortOrderAscNameAsc(String tenantId);

    boolean existsByTenantIdAndNameIgnoreCase(String tenantId, String name);
}

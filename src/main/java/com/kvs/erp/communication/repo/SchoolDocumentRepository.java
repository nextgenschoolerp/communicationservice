package com.kvs.erp.communication.repo;

import com.kvs.erp.communication.entity.SchoolDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SchoolDocumentRepository extends JpaRepository<SchoolDocument, UUID> {

    List<SchoolDocument> findByTenantIdOrderByModifiedOnDescFileNameAsc(String tenantId);

    List<SchoolDocument> findByTenantIdAndFolderIdOrderByModifiedOnDescFileNameAsc(String tenantId, UUID folderId);
}

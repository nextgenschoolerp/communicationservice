package com.kvs.erp.communication.repo;

import com.kvs.erp.communication.entity.DailyBulletinPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface DailyBulletinPostRepository extends JpaRepository<DailyBulletinPost, UUID> {

    List<DailyBulletinPost> findByTenantIdAndEffectiveDate(String tenantId, LocalDate date);

    List<DailyBulletinPost> findByTenantIdAndBulletinTypeAndEffectiveDate(String tenantId, String type, LocalDate date);
}

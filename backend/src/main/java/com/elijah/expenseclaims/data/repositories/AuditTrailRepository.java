package com.elijah.expenseclaims.data.repositories;

import com.elijah.expenseclaims.data.models.AuditTrail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditTrailRepository extends JpaRepository<AuditTrail, Long> {
}
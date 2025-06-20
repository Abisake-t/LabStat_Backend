package com.scube.bx.backend.db.repository;

import com.scube.audit.auditable.repositories.AuditableEntityRepository;
import com.scube.bx.backend.db.entity.User;

public interface UserRepository extends  AuditableEntityRepository<User, Long>  {
}

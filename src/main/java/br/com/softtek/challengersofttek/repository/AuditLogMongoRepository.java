package br.com.softtek.challengersofttek.repository;

import br.com.softtek.challengersofttek.model.AuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogMongoRepository extends MongoRepository<AuditLog, String> {
}


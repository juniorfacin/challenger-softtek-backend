package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.model.AuditLog;
import lombok.extern.log4j.Log4j;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
public class AuditLogService {
    @Autowired
    @Qualifier("auditMongoTemplate")
    private MongoTemplate auditMongoTemplate;


    public void logSave(String username, String action, String entity, String entityId, Object oldValue, Object newValue) {
        log.info("Salvando no bd auditoria, ação: " + action + " entidade: " + entity + " usuario: " + username);
        AuditLog logSave = new AuditLog();
        logSave.setUsername(username);
        logSave.setAction(action);
        logSave.setEntity(entity);
        logSave.setEntityId(entityId);
        logSave.setOldValue(oldValue);
        logSave.setNewValue(newValue);
        logSave.setTimestamp(LocalDateTime.now());
        auditMongoTemplate.save(logSave);
        log.info("Ação salva no bd auditoria com sucesso.");
    }
}

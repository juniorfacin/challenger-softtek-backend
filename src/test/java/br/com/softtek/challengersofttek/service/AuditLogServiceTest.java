package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.model.AuditLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuditLogServiceTest {

    @Mock
    private MongoTemplate auditMongoTemplate;

    @InjectMocks
    private AuditLogService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLogSave() {
        String username = "user";
        String action = "CREATE";
        String entity = "Entity";
        String entityId = "123";
        Object oldValue = null;
        Object newValue = "novo valor";

        service.logSave(username, action, entity, entityId, oldValue, newValue);

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditMongoTemplate, times(1)).save(captor.capture());
        AuditLog log = captor.getValue();
        assertEquals(username, log.getUsername());
        assertEquals(action, log.getAction());
        assertEquals(entity, log.getEntity());
        assertEquals(entityId, log.getEntityId());
        assertNull(log.getOldValue());
        assertEquals(newValue, log.getNewValue());
        assertNotNull(log.getTimestamp());
    }
}


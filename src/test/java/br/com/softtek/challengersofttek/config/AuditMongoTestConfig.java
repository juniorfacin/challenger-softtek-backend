package br.com.softtek.challengersofttek.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.mockito.Mockito;

@TestConfiguration
@Profile("test")
public class AuditMongoTestConfig {

    @Bean(name = "auditMongoTemplate")
    public MongoTemplate auditMongoTemplate() {
        // Retorna um mock para evitar dependência real do MongoDB
        return Mockito.mock(MongoTemplate.class);
    }
}

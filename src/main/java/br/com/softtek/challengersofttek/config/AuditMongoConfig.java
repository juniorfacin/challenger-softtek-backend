package br.com.softtek.challengersofttek.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
@Profile("!test")
public class AuditMongoConfig {

    @Value("${audit.mongodb.uri}")
    private String auditMongoUri;

    @Value("${audit.mongodb.database}")
    private String auditMongoDatabase;

    @Bean(name = "auditMongoClient")
    public MongoClient auditMongoClient() {
        return MongoClients.create(auditMongoUri);
    }

    @Bean(name = "auditMongoTemplate")
    public MongoTemplate auditMongoTemplate() {
        return new MongoTemplate(auditMongoClient(), auditMongoDatabase);
    }
}

package br.com.softtek.challengersofttek.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "audit_db")
public class AuditLog {
    @Id
    private String id;
    private String username;
    private String action;
    private String entity;
    private String entityId;
    private Object oldValue;
    private Object newValue;
    @CreatedDate
    private LocalDateTime timestamp;
}


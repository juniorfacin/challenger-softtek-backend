package br.com.softtek.challengersofttek.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
@Document(collection = "anon_users")
public class AnonUserModel {

    @Id
    private String id;

    @Indexed(unique = true)
    private String tokenHash;

    private boolean active;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Indexed(name = "ix_anon_lastSeen_ttl", expireAfterSeconds = 7776000) // 90d
    private LocalDateTime lastSeenAt;

    private LocalDateTime revogadoEm;
}

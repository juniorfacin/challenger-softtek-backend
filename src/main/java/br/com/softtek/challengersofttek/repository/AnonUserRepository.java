// src/main/java/br/com/softtek/challengersofttek/repository/AnonUserRepository.java
package br.com.softtek.challengersofttek.repository;

import br.com.softtek.challengersofttek.model.AnonUserModel;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface AnonUserRepository extends MongoRepository<AnonUserModel, String> {
    Optional<AnonUserModel> findByTokenHashAndActiveTrue(String tokenHash);
}

package br.com.softtek.challengersofttek.repository;

import br.com.softtek.challengersofttek.model.UsuarioModel;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends MongoRepository<UsuarioModel, String> {
    boolean existsByEmail(String email);
    Optional<UsuarioModel> findByEmail(String email);
}


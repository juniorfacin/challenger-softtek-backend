package br.com.softtek.challengersofttek.repository;

import br.com.softtek.challengersofttek.model.RelacaoLiderancaModel;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RelacaoLiderancaRepository extends MongoRepository<RelacaoLiderancaModel, String> {

    Page<RelacaoLiderancaModel> findAllByUsuarioAnonimoId(String usuarioAnonimoId, Pageable pageable);

    Optional<RelacaoLiderancaModel> findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
        String usuarioAnonimoId,
        Instant startOfDay,
        Instant endOfDay
    );

    List<RelacaoLiderancaModel> findAllByUsuarioAnonimoIdAndCreatedAtBetween(
        String usuarioAnonimoId, Instant startInclusive, Instant endExclusive
    );

    List<RelacaoLiderancaModel> findAllByCreatedAtBetween(Instant startInclusive, Instant endExclusive);
}

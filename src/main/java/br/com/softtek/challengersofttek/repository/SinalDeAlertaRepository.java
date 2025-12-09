package br.com.softtek.challengersofttek.repository;

import br.com.softtek.challengersofttek.model.SinalDeAlertaModel;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SinalDeAlertaRepository extends MongoRepository<SinalDeAlertaModel, String> {

    Page<SinalDeAlertaModel> findAllByUsuarioAnonimoId(String usuarioAnonimoId, Pageable pageable);

    Optional<SinalDeAlertaModel> findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
            String usuarioAnonimoId,
            Instant startOfDay,
            Instant endOfDay
    );

    List<SinalDeAlertaModel> findAllByUsuarioAnonimoIdAndCreatedAtBetween(
        String usuarioAnonimoId, Instant startInclusive, Instant endExclusive
    );

    List<SinalDeAlertaModel> findAllByCreatedAtBetween(Instant startInclusive, Instant endExclusive);
}

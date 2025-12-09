package br.com.softtek.challengersofttek.repository;

import br.com.softtek.challengersofttek.model.DiagnosticoClimaModel;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DiagnosticoClimaRepository extends MongoRepository<DiagnosticoClimaModel, String> {

    Page<DiagnosticoClimaModel> findAllByUsuarioAnonimoId(String usuarioAnonimoId, Pageable pageable);

    Optional<DiagnosticoClimaModel> findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
        String usuarioAnonimoId,
        Instant startOfDay,
        Instant endOfDay
    );

        List<DiagnosticoClimaModel> findAllByUsuarioAnonimoIdAndCreatedAtBetween(
        String usuarioAnonimoId, Instant startInclusive, Instant endExclusive
    );

      List<DiagnosticoClimaModel> findAllByCreatedAtBetween(Instant startInclusive, Instant endExclusive);
}

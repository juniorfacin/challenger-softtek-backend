package br.com.softtek.challengersofttek.repository;

import br.com.softtek.challengersofttek.model.MapeamentoRiscoModel;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MapeamentoRiscoRepository extends MongoRepository<MapeamentoRiscoModel, String> {

    Page<MapeamentoRiscoModel> findAllByUsuarioAnonimoId(String usuarioAnonimoId, Pageable pageable);

    Optional<MapeamentoRiscoModel> findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
        String usuarioAnonimoId,
        Instant startOfDay,
        Instant endOfDay
    );

    List<MapeamentoRiscoModel> findAllByUsuarioAnonimoIdAndCreatedAtBetween(
        String usuarioAnonimoId, Instant startInclusive, Instant endExclusive
    );

    List<MapeamentoRiscoModel> findAllByCreatedAtBetween(Instant startInclusive, Instant endExclusive);
}

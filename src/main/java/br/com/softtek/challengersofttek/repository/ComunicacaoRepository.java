package br.com.softtek.challengersofttek.repository;

import br.com.softtek.challengersofttek.model.ComunicacaoModel;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ComunicacaoRepository extends MongoRepository<ComunicacaoModel, String> {

    Page<ComunicacaoModel> findAllByUsuarioAnonimoId(String usuarioAnonimoId, Pageable pageable);

    Optional<ComunicacaoModel> findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
        String usuarioAnonimoId,
        Instant startOfDay,
        Instant endOfDay
    );

    List<ComunicacaoModel> findAllByUsuarioAnonimoIdAndCreatedAtBetween(
        Instant startInclusive, Instant endExclusive
    );

      List<ComunicacaoModel> findAllByCreatedAtBetween(Instant startInclusive, Instant endExclusive);
}

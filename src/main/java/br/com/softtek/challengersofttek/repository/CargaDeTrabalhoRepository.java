package br.com.softtek.challengersofttek.repository;

import br.com.softtek.challengersofttek.model.CargaDeTrabalhoModel;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CargaDeTrabalhoRepository extends MongoRepository<CargaDeTrabalhoModel, String> {

    Page<CargaDeTrabalhoModel> findAllByUsuarioAnonimoId(String usuarioAnonimoId, Pageable pageable);

    Optional<CargaDeTrabalhoModel> findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
        String usuarioAnonimoId,
        Instant startOfDay,
        Instant endOfDay
    );

    List<CargaDeTrabalhoModel> findAllByUsuarioAnonimoIdAndCreatedAtBetween(
        String usuarioAnonimoId, Instant startInclusive, Instant endExclusive
    );

    List<CargaDeTrabalhoModel> findAllByCreatedAtBetween(Instant startInclusive, Instant endExclusive);
}

package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.config.AnonContext;
import br.com.softtek.challengersofttek.dto.metrics.MetricsMensaisDTO;
import br.com.softtek.challengersofttek.helpers.DateRangeUtils;
import br.com.softtek.challengersofttek.model.RelacaoLiderancaModel;
import br.com.softtek.challengersofttek.repository.RelacaoLiderancaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import static br.com.softtek.challengersofttek.helpers.AvaliacaoRules.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class RelacaoLiderancaService {

    private final RelacaoLiderancaRepository repository;
    private final AnonContext anon;
    private final AuditLogService auditLogService;
    private final ZoneId zone = ZoneId.systemDefault();

    public RelacaoLiderancaModel salvar(RelacaoLiderancaModel registro) {
        log.info("Iniciando salvar(RelacaoLiderancaModel) com registro: {}", registro);
        final String anonId = anon.currentAnonUserId();
        if (registro.getUsuarioAnonimoId() == null) {
            log.info("Usuario de id: {}", anonId);
            if (anonId != null) {
                registro.setUsuarioAnonimoId(anonId);
                log.info("Id do usuario {} inserido na avaliação", anonId);
            } else {
                log.error("X-Anon-Token obrigatório não informado");
                throw new IllegalStateException("X-Anon-Token obrigatório");
            }
        }

        LocalDate hoje = LocalDate.now(zone);
        Instant inicioDia = hoje.atStartOfDay(zone).toInstant();
        Instant fimDia = hoje.plusDays(1).atStartOfDay(zone).toInstant();

        repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
            registro.getUsuarioAnonimoId(), inicioDia, fimDia
        ).ifPresent(existing -> {
            log.error("Já existe uma avaliação para hoje para o usuário: {}", registro.getUsuarioAnonimoId());
            throw new IllegalStateException("Já existe uma avaliação para hoje");
        });

        log.info("Salvando relação liderança: {}", registro);
        auditLogService.logSave(
            registro.getUsuarioAnonimoId(),
            "CREATE",
            "RelacaoLideranca",
            registro.getId(),
            null,
            registro
        );
        return repository.save(registro);
    }

    public Optional<RelacaoLiderancaModel> buscarPorId(String id) {
        return repository.findById(id);
    }

    public Page<RelacaoLiderancaModel> listar(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<RelacaoLiderancaModel> listarPorUsuario(String usuarioAnonimoId, Pageable pageable) {
        return repository.findAllByUsuarioAnonimoId(usuarioAnonimoId, pageable);
    }

    public void deletar(String id) {
        RelacaoLiderancaModel old = repository.findById(id).orElse(null);
        repository.deleteById(id);
        auditLogService.logSave(
            anon.currentAnonUserId(),
            "DELETE",
            "RelacaoLideranca",
            id,
            old,
            null
        );
    }

    public RelacaoLiderancaModel atualizar(String id, RelacaoLiderancaModel registroAtualizado) {
        log.info("Iniciando atualizar(String, RelacaoLiderancaModel) com id: {}, registro: {}", id, registroAtualizado);

        RelacaoLiderancaModel registroExistente = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Registro de relação com liderança não encontrado com id: " + id));

        RelacaoLiderancaModel estadoAnterior = new RelacaoLiderancaModel();
        estadoAnterior.setId(registroExistente.getId());
        estadoAnterior.setInteresseBemEstar(registroExistente.getInteresseBemEstar());
        estadoAnterior.setDisponivelParaOuvir(registroExistente.getDisponivelParaOuvir());
        estadoAnterior.setConfortoParaReportar(registroExistente.getConfortoParaReportar());
        estadoAnterior.setReconheceEntregas(registroExistente.getReconheceEntregas());
        estadoAnterior.setConfiancaTransparencia(registroExistente.getConfiancaTransparencia());
        estadoAnterior.setUsuarioAnonimoId(registroExistente.getUsuarioAnonimoId());
        estadoAnterior.setCreatedAt(registroExistente.getCreatedAt());
        estadoAnterior.setUpdatedAt(registroExistente.getUpdatedAt());

        registroExistente.setInteresseBemEstar(registroAtualizado.getInteresseBemEstar());
        registroExistente.setDisponivelParaOuvir(registroAtualizado.getDisponivelParaOuvir());
        registroExistente.setConfortoParaReportar(registroAtualizado.getConfortoParaReportar());
        registroExistente.setReconheceEntregas(registroAtualizado.getReconheceEntregas());
        registroExistente.setConfiancaTransparencia(registroAtualizado.getConfiancaTransparencia());

        RelacaoLiderancaModel registroSalvo = repository.save(registroExistente);

        auditLogService.logSave(
                anon.currentAnonUserId(),
                "UPDATE",
                "RelacaoLideranca",
                id,
                estadoAnterior,
                registroSalvo
        );

        log.info("Registro de relação com liderança atualizado com sucesso: {}", registroSalvo);
        return registroSalvo;
    }

    public MetricsMensaisDTO metricsDoMes(Integer ano, Integer mes) {
        ZonedDateTime now = ZonedDateTime.now(zone);

        int y, m;

        if (ano == null && mes == null) {
            y = now.getYear();
            m = now.getMonthValue();
            log.info("Nenhum parâmetro fornecido. Usando mês atual: {}/{}", m, y);
        } else if (ano != null && mes == null) {
            return calcularMetricasAnuais(ano);
        } else if (ano == null && mes != null) {
            y = now.getYear();
            m = mes;
            log.info("Apenas mês fornecido. Usando ano atual: {}/{}", m, y);
        } else {
            y = ano;
            m = mes;
            log.info("Parâmetros específicos fornecidos: {}/{}", m, y);
        }

        Instant inicio = DateRangeUtils.inicioDoMes(y, m, zone);
        Instant fimExclusivo = DateRangeUtils.fimDoMesExclusivo(y, m, zone);

        List<RelacaoLiderancaModel> registros = repository
            .findAllByCreatedAtBetween(inicio, fimExclusivo);

        if (registros.isEmpty()) {
            log.info("Nenhum registro encontrado para {}/{}", m, y);
            return new MetricsMensaisDTO(inicio, fimExclusivo, y, m, 0.0, "Sem nível", "Sem resultado");
        }

        double somaMedias = 0.0;
        int registrosValidos = 0;
        int registrosInvalidos = 0;

        var frequenciasInteresse = new java.util.HashMap<Integer, Integer>();
        var frequenciasDisponivel = new java.util.HashMap<Integer, Integer>();
        var frequenciasConforto = new java.util.HashMap<Integer, Integer>();
        var frequenciasReconhece = new java.util.HashMap<Integer, Integer>();
        var frequenciasConfianca = new java.util.HashMap<Integer, Integer>();

        for (RelacaoLiderancaModel r : registros) {
            if (r.getInteresseBemEstar() != null &&
                    r.getDisponivelParaOuvir() != null &&
                    r.getConfortoParaReportar() != null &&
                    r.getReconheceEntregas() != null &&
                    r.getConfiancaTransparencia() != null) {

                double medDia = media(List.of(
                    r.getInteresseBemEstar(),
                    r.getDisponivelParaOuvir(),
                    r.getConfortoParaReportar(),
                    r.getReconheceEntregas(),
                    r.getConfiancaTransparencia()
                ));
                somaMedias += medDia;
                registrosValidos++;

                contarFrequencia(frequenciasInteresse, r.getInteresseBemEstar());
                contarFrequencia(frequenciasDisponivel, r.getDisponivelParaOuvir());
                contarFrequencia(frequenciasConforto, r.getConfortoParaReportar());
                contarFrequencia(frequenciasReconhece, r.getReconheceEntregas());
                contarFrequencia(frequenciasConfianca, r.getConfiancaTransparencia());
            } else {
                registrosInvalidos++;
            }
        }

        if (registrosValidos == 0) {
            log.warn("Todos os {} registros encontrados para {}/{} possuem dados inválidos",
                    registros.size(), m, y);
            return new MetricsMensaisDTO(inicio, fimExclusivo, y, m, 0.0, "Sem nível", "Sem resultado");
        }

        double mediaMensal = round2(somaMedias / registrosValidos);
        String nivel = classificar(mediaMensal);
        String resultado = calcularResultadoMaisFrequente(
            frequenciasInteresse, frequenciasDisponivel, frequenciasConforto,
            frequenciasReconhece, frequenciasConfianca
        );

        log.info("Métricas calculadas para {}/{}: {} registros válidos de {} totais, {} inválidos, média {}, classificação '{}', resultado '{}'",
                m, y, registrosValidos, registros.size(), registrosInvalidos, mediaMensal, nivel, resultado);

        return new MetricsMensaisDTO(inicio, fimExclusivo, y, m, mediaMensal, nivel, resultado);
    }

    private MetricsMensaisDTO calcularMetricasAnuais(Integer ano) {
        ZonedDateTime now = ZonedDateTime.now(zone);
        int y = (ano == null ? now.getYear() : ano);

        Instant inicioAno = DateRangeUtils.inicioDoMes(y, 1, zone);
        Instant fimAno = DateRangeUtils.inicioDoMes(y + 1, 1, zone);

        List<RelacaoLiderancaModel> registros = repository
                .findAllByCreatedAtBetween(inicioAno, fimAno);

        if (registros.isEmpty()) {
            log.info("Nenhum registro encontrado para o ano {}", y);
            return new MetricsMensaisDTO(inicioAno, fimAno, y, 0, 0.0, "Sem nível", "Sem resultado");
        }

        double somaMedias = 0.0;
        int registrosValidos = 0;
        int registrosInvalidos = 0;

        for (RelacaoLiderancaModel r : registros) {
            if (r.getInteresseBemEstar() != null &&
                    r.getDisponivelParaOuvir() != null &&
                    r.getConfortoParaReportar() != null &&
                    r.getReconheceEntregas() != null &&
                    r.getConfiancaTransparencia() != null) {

                double medDia = media(List.of(
                    r.getInteresseBemEstar(),
                    r.getDisponivelParaOuvir(),
                    r.getConfortoParaReportar(),
                    r.getReconheceEntregas(),
                    r.getConfiancaTransparencia()
                ));
                somaMedias += medDia;
                registrosValidos++;
            } else {
                registrosInvalidos++;
            }
        }

        if (registrosValidos == 0) {
            log.warn("Todos os {} registros encontrados para o ano {} possuem dados inválidos",
                    registros.size(), y);
            return new MetricsMensaisDTO(inicioAno, fimAno, y, 0, 0.0, "Sem nível", "Sem resultado");
        }

        double mediaAnual = round2(somaMedias / registrosValidos);
        String nivel = classificar(mediaAnual);

        log.info("Métricas anuais calculadas para {}: {} registros válidos de {} totais, {} inválidos, média anual {}, classificação '{}'",
                y, registrosValidos, registros.size(), registrosInvalidos, mediaAnual, nivel);

        return new MetricsMensaisDTO(inicioAno, fimAno, y, 0, mediaAnual, nivel, "Sem resultado");
    }

    private void contarFrequencia(java.util.Map<Integer, Integer> frequencias, Integer valor) {
        if (valor != null && valor > 0) {
            frequencias.put(valor, frequencias.getOrDefault(valor, 0) + 1);
        }
    }

    private String calcularResultadoMaisFrequente(
            java.util.Map<Integer, Integer> frequenciasInteresse,
            java.util.Map<Integer, Integer> frequenciasDisponivel,
            java.util.Map<Integer, Integer> frequenciasConforto,
            java.util.Map<Integer, Integer> frequenciasReconhece,
            java.util.Map<Integer, Integer> frequenciasConfianca) {

        var frequenciasGerais = new java.util.HashMap<Integer, Integer>();

        consolidarFrequencias(frequenciasGerais, frequenciasInteresse);
        consolidarFrequencias(frequenciasGerais, frequenciasDisponivel);
        consolidarFrequencias(frequenciasGerais, frequenciasConforto);
        consolidarFrequencias(frequenciasGerais, frequenciasReconhece);
        consolidarFrequencias(frequenciasGerais, frequenciasConfianca);

        if (frequenciasGerais.isEmpty()) {
            return "Sem resultado";
        }

        int valorMaisFrequente = frequenciasGerais.entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse(0);

        if (valorMaisFrequente >= 1.0 && valorMaisFrequente <= 2.4) {
            return "Atenção";
        } else if (valorMaisFrequente >= 2.5 && valorMaisFrequente <= 3.4) {
            return "Zona de alerta";
        } else if (valorMaisFrequente >= 3.5 && valorMaisFrequente <= 5.0) {
            return "Ambiente saudável";
        } else {
            return "Sem resultado";
        }
    }

    private void consolidarFrequencias(java.util.Map<Integer, Integer> frequenciasGerais, java.util.Map<Integer, Integer> frequenciasEspecificas) {
        for (var entry : frequenciasEspecificas.entrySet()) {
            frequenciasGerais.put(entry.getKey(), frequenciasGerais.getOrDefault(entry.getKey(), 0) + entry.getValue());
        }
    }
}

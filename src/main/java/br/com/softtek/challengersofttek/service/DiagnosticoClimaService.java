package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.config.AnonContext;
import br.com.softtek.challengersofttek.dto.metrics.MetricsMensaisDTO;
import br.com.softtek.challengersofttek.helpers.DateRangeUtils;
import br.com.softtek.challengersofttek.model.DiagnosticoClimaModel;
import br.com.softtek.challengersofttek.repository.DiagnosticoClimaRepository;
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
public class DiagnosticoClimaService {

    private final DiagnosticoClimaRepository repository;
    private final AnonContext anon;
    private final AuditLogService auditLogService;
    private final ZoneId zone = ZoneId.systemDefault();

    public DiagnosticoClimaModel salvar(DiagnosticoClimaModel registro) {
        log.info("Iniciando salvar(DiagnosticoClimaModel) com registro: {}", registro);
        final String anonId = anon.currentAnonUserId();
        if (registro.getUsuarioAnonimoId() == null) {
            log.info("Usuario de id: {}", anonId);
            if (anonId != null) {
                registro.setUsuarioAnonimoId(anonId);
                log.info("Id do usuario {} inserido no diagnóstico de clima", anonId);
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
            log.error("Já existe um diagnóstico para hoje para o usuário: {}", registro.getUsuarioAnonimoId());
            throw new IllegalStateException("Já existe um diagnóstico para hoje");
        });

        log.info("Salvando diagnóstico de clima: {}", registro);
        auditLogService.logSave(
                registro.getUsuarioAnonimoId(),
                "CREATE",
                "DiagnosticoClima",
                registro.getId(),
                null,
                registro
        );
        return repository.save(registro);
    }

    public Optional<DiagnosticoClimaModel> buscarPorId(String id) {
        log.info("Buscando DiagnosticoClimaModel por id: {}", id);
        return repository.findById(id);
    }

    public Page<DiagnosticoClimaModel> listar(Pageable pageable) {
        log.info("Listando DiagnosticoClimaModel com paginação: {}", pageable);
        return repository.findAll(pageable);
    }

    public Page<DiagnosticoClimaModel> listarPorUsuario(String usuarioAnonimoId, Pageable pageable) {
        log.info("Listando DiagnosticoClimaModel para o usuário: {} com paginação: {}", usuarioAnonimoId, pageable);
        return repository.findAllByUsuarioAnonimoId(usuarioAnonimoId, pageable);
    }

    public void deletar(String id) {
        log.info("Deletando DiagnosticoClimaModel com id: {}", id);
        DiagnosticoClimaModel old = repository.findById(id).orElse(null);
        repository.deleteById(id);
        auditLogService.logSave(
                anon.currentAnonUserId(),
                "DELETE",
                "DiagnosticoClima",
                id,
                old,
                null
        );
    }

    public DiagnosticoClimaModel atualizar(String id, DiagnosticoClimaModel registroAtualizado) {
        log.info("Iniciando atualizar(String, DiagnosticoClimaModel) com id: {}, registro: {}", id, registroAtualizado);

        DiagnosticoClimaModel registroExistente = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Diagnóstico de clima não encontrado com id: " + id));

        DiagnosticoClimaModel estadoAnterior = new DiagnosticoClimaModel();
        estadoAnterior.setId(registroExistente.getId());
        estadoAnterior.setRelacionamentoChefe(registroExistente.getRelacionamentoChefe());
        estadoAnterior.setRelacionamentoColegas(registroExistente.getRelacionamentoColegas());
        estadoAnterior.setTratadoComRespeito(registroExistente.getTratadoComRespeito());
        estadoAnterior.setRelacionamentoSaudavel(registroExistente.getRelacionamentoSaudavel());
        estadoAnterior.setLiberdadeExpressao(registroExistente.getLiberdadeExpressao());
        estadoAnterior.setSentirseAcolhido(registroExistente.getSentirseAcolhido());
        estadoAnterior.setEspiritCooperacao(registroExistente.getEspiritCooperacao());
        estadoAnterior.setUsuarioAnonimoId(registroExistente.getUsuarioAnonimoId());
        estadoAnterior.setCreatedAt(registroExistente.getCreatedAt());
        estadoAnterior.setUpdatedAt(registroExistente.getUpdatedAt());

        registroExistente.setRelacionamentoChefe(registroAtualizado.getRelacionamentoChefe());
        registroExistente.setRelacionamentoColegas(registroAtualizado.getRelacionamentoColegas());
        registroExistente.setTratadoComRespeito(registroAtualizado.getTratadoComRespeito());
        registroExistente.setRelacionamentoSaudavel(registroAtualizado.getRelacionamentoSaudavel());
        registroExistente.setLiberdadeExpressao(registroAtualizado.getLiberdadeExpressao());
        registroExistente.setSentirseAcolhido(registroAtualizado.getSentirseAcolhido());
        registroExistente.setEspiritCooperacao(registroAtualizado.getEspiritCooperacao());

        DiagnosticoClimaModel registroSalvo = repository.save(registroExistente);

        auditLogService.logSave(
                anon.currentAnonUserId(),
                "UPDATE",
                "DiagnosticoClima",
                id,
                estadoAnterior,
                registroSalvo
        );

        log.info("Diagnóstico de clima atualizado com sucesso: {}", registroSalvo);
        return registroSalvo;
    }

    // ===== MÉTRICAS MENSAIS =====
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

        List<DiagnosticoClimaModel> registros = repository
                .findAllByCreatedAtBetween(inicio, fimExclusivo);

        if (registros.isEmpty()) {
            log.info("Nenhum registro encontrado para {}/{}", m, y);
            return new MetricsMensaisDTO(inicio, fimExclusivo, y, m, 0.0, "Sem nível", "Sem resultado");
        }

        double somaMedias = 0.0;
        int registrosValidos = 0;
        int registrosInvalidos = 0;

        var frequenciasChefe = new java.util.HashMap<Integer, Integer>();
        var frequenciasColegas = new java.util.HashMap<Integer, Integer>();
        var frequenciasRespeito = new java.util.HashMap<Integer, Integer>();
        var frequenciasSaudavel = new java.util.HashMap<Integer, Integer>();
        var frequenciasLiberdade = new java.util.HashMap<Integer, Integer>();
        var frequenciasAcolhido = new java.util.HashMap<Integer, Integer>();
        var frequenciasCooperacao = new java.util.HashMap<Integer, Integer>();

        for (DiagnosticoClimaModel r : registros) {
            if (r.getRelacionamentoChefe() != null &&
                    r.getRelacionamentoColegas() != null &&
                    r.getTratadoComRespeito() != null &&
                    r.getRelacionamentoSaudavel() != null &&
                    r.getLiberdadeExpressao() != null &&
                    r.getSentirseAcolhido() != null &&
                    r.getEspiritCooperacao() != null) {

                double medDia = media(List.of(
                        r.getRelacionamentoChefe(),
                        r.getRelacionamentoColegas(),
                        r.getTratadoComRespeito(),
                        r.getRelacionamentoSaudavel(),
                        r.getLiberdadeExpressao(),
                        r.getSentirseAcolhido(),
                        r.getEspiritCooperacao()
                ));
                somaMedias += medDia;
                registrosValidos++;

                contarFrequencia(frequenciasChefe, r.getRelacionamentoChefe());
                contarFrequencia(frequenciasColegas, r.getRelacionamentoColegas());
                contarFrequencia(frequenciasRespeito, r.getTratadoComRespeito());
                contarFrequencia(frequenciasSaudavel, r.getRelacionamentoSaudavel());
                contarFrequencia(frequenciasLiberdade, r.getLiberdadeExpressao());
                contarFrequencia(frequenciasAcolhido, r.getSentirseAcolhido());
                contarFrequencia(frequenciasCooperacao, r.getEspiritCooperacao());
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
            frequenciasChefe, frequenciasColegas, frequenciasRespeito,
            frequenciasSaudavel, frequenciasLiberdade, frequenciasAcolhido, frequenciasCooperacao
        );

        log.info("Métricas calculadas para {}/{}: {} registros válidos de {} totais, {} inválidos, média {}, classificação '{}', resultado '{}'",
                m, y, registrosValidos, registros.size(), registrosInvalidos, mediaMensal, nivel, resultado);

        return new MetricsMensaisDTO(inicio, fimExclusivo, y, m, mediaMensal, nivel, resultado);
    }

    // ===== MÉTRICAS ANUAIS =====
    private MetricsMensaisDTO calcularMetricasAnuais(Integer ano) {
        ZonedDateTime now = ZonedDateTime.now(zone);
        int y = (ano == null ? now.getYear() : ano);

        Instant inicioAno = DateRangeUtils.inicioDoMes(y, 1, zone);
        Instant fimAno = DateRangeUtils.inicioDoMes(y + 1, 1, zone);

        List<DiagnosticoClimaModel> registros = repository
                .findAllByCreatedAtBetween(inicioAno, fimAno);

        if (registros.isEmpty()) {
            log.info("Nenhum registro encontrado para o ano {}", y);
            return new MetricsMensaisDTO(inicioAno, fimAno, y, 0, 0.0, "Sem nível", "Sem resultado");
        }

        double somaMedias = 0.0;
        int registrosValidos = 0;
        int registrosInvalidos = 0;

        for (DiagnosticoClimaModel r : registros) {
            if (r.getRelacionamentoChefe() != null &&
                    r.getRelacionamentoColegas() != null &&
                    r.getTratadoComRespeito() != null &&
                    r.getRelacionamentoSaudavel() != null &&
                    r.getLiberdadeExpressao() != null &&
                    r.getSentirseAcolhido() != null &&
                    r.getEspiritCooperacao() != null) {

                double medDia = media(List.of(
                        r.getRelacionamentoChefe(),
                        r.getRelacionamentoColegas(),
                        r.getTratadoComRespeito(),
                        r.getRelacionamentoSaudavel(),
                        r.getLiberdadeExpressao(),
                        r.getSentirseAcolhido(),
                        r.getEspiritCooperacao()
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

        // Para métricas anuais, usamos mês = 0 para indicar que é uma consulta anual
        return new MetricsMensaisDTO(inicioAno, fimAno, y, 0, mediaAnual, nivel, "Sem resultado");
    }

    // ===== MÉTODOS AUXILIARES =====
    private void contarFrequencia(java.util.Map<Integer, Integer> frequencias, Integer valor) {
        if (valor != null && valor > 0) {
            frequencias.put(valor, frequencias.getOrDefault(valor, 0) + 1);
        }
    }

    private String calcularResultadoMaisFrequente(
            java.util.Map<Integer, Integer> frequenciasChefe,
            java.util.Map<Integer, Integer> frequenciasColegas,
            java.util.Map<Integer, Integer> frequenciasRespeito,
            java.util.Map<Integer, Integer> frequenciasSaudavel,
            java.util.Map<Integer, Integer> frequenciasLiberdade,
            java.util.Map<Integer, Integer> frequenciasAcolhido,
            java.util.Map<Integer, Integer> frequenciasCooperacao) {

        var frequenciasGerais = new java.util.HashMap<Integer, Integer>();

        consolidarFrequencias(frequenciasGerais, frequenciasChefe);
        consolidarFrequencias(frequenciasGerais, frequenciasColegas);
        consolidarFrequencias(frequenciasGerais, frequenciasRespeito);
        consolidarFrequencias(frequenciasGerais, frequenciasSaudavel);
        consolidarFrequencias(frequenciasGerais, frequenciasLiberdade);
        consolidarFrequencias(frequenciasGerais, frequenciasAcolhido);
        consolidarFrequencias(frequenciasGerais, frequenciasCooperacao);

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

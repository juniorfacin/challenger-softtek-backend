// src/main/java/br/com/softtek/challengersofttek/service/ComunicacaoService.java
package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.config.AnonContext;
import br.com.softtek.challengersofttek.dto.metrics.MetricsMensaisDTO;
import br.com.softtek.challengersofttek.helpers.DateRangeUtils;
import br.com.softtek.challengersofttek.model.ComunicacaoModel;
import br.com.softtek.challengersofttek.repository.ComunicacaoRepository;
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
public class ComunicacaoService {

    private final ComunicacaoRepository repository;
    private final AnonContext anon;
    private final AuditLogService auditLogService;
    private final ZoneId zone = ZoneId.systemDefault();

    public ComunicacaoModel salvar(ComunicacaoModel registro) {
        final String anonId = anon.currentAnonUserId();
        if (registro.getUsuarioAnonimoId() == null) {
            log.info("Usuario de id: {}", anonId);
            if (anonId != null) {
                registro.setUsuarioAnonimoId(anonId);
                log.info("Id do usuario {} inserido na avaliação de comunicação", anonId);
            } else {
                throw new IllegalStateException("X-Anon-Token obrigatório");
            }
        }

        LocalDate hoje = LocalDate.now(zone);
        Instant inicioDia = hoje.atStartOfDay(zone).toInstant();
        Instant fimDia = hoje.plusDays(1).atStartOfDay(zone).toInstant();

        repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
                registro.getUsuarioAnonimoId(), inicioDia, fimDia
        ).ifPresent(existing -> {
            throw new IllegalStateException("Já existe uma avaliação de comunicação para hoje");
        });

        log.info("Salvando avaliação de comunicação: {}", registro);
        auditLogService.logSave(
                registro.getUsuarioAnonimoId(),
                "CREATE",
                "Comunicacao",
                registro.getId(),
                null,
                registro
        );
        return repository.save(registro);
    }

    public Optional<ComunicacaoModel> buscarPorId(String id) {
        return repository.findById(id);
    }

    public Page<ComunicacaoModel> listar(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<ComunicacaoModel> listarPorUsuario(String usuarioAnonimoId, Pageable pageable) {
        return repository.findAllByUsuarioAnonimoId(usuarioAnonimoId, pageable);
    }

    public void deletar(String id) {
        ComunicacaoModel existente = repository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Avaliação de comunicação não encontrada"));
        repository.deleteById(id);
        auditLogService.logSave(
                existente.getUsuarioAnonimoId(),
                "DELETE",
                "Comunicacao",
                id,
                existente,
                null
        );
    }

    public ComunicacaoModel atualizar(String id, ComunicacaoModel registroAtualizado) {
        log.info("Iniciando atualizar(String, ComunicacaoModel) com id: {}, registro: {}", id, registroAtualizado);

        ComunicacaoModel registroExistente = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Avaliação de comunicação não encontrada com id: " + id));

        ComunicacaoModel estadoAnterior = new ComunicacaoModel();
        estadoAnterior.setId(registroExistente.getId());
        estadoAnterior.setOrientacoesClaras(registroExistente.getOrientacoesClaras());
        estadoAnterior.setComunicacaoAberta(registroExistente.getComunicacaoAberta());
        estadoAnterior.setInformacoesEficientes(registroExistente.getInformacoesEficientes());
        estadoAnterior.setClarezaMetas(registroExistente.getClarezaMetas());
        estadoAnterior.setUsuarioAnonimoId(registroExistente.getUsuarioAnonimoId());
        estadoAnterior.setCreatedAt(registroExistente.getCreatedAt());
        estadoAnterior.setUpdatedAt(registroExistente.getUpdatedAt());

        registroExistente.setOrientacoesClaras(registroAtualizado.getOrientacoesClaras());
        registroExistente.setComunicacaoAberta(registroAtualizado.getComunicacaoAberta());
        registroExistente.setInformacoesEficientes(registroAtualizado.getInformacoesEficientes());
        registroExistente.setClarezaMetas(registroAtualizado.getClarezaMetas());


        ComunicacaoModel registroSalvo = repository.save(registroExistente);

        auditLogService.logSave(
                anon.currentAnonUserId(),
                "UPDATE",
                "Comunicacao",
                id,
                estadoAnterior,
                registroSalvo
        );

        log.info("Avaliação de comunicação atualizada com sucesso: {}", registroSalvo);
        return registroSalvo;
    }

    // ===== NOVO: métricas mensais =====
    public MetricsMensaisDTO metricsDoMes(Integer ano, Integer mes) {
        ZonedDateTime now = ZonedDateTime.now(zone);

        int y, m;

        if (ano == null && mes == null) {
            // Se nenhum parâmetro fornecido, usar mês atual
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

        // Remover verificação de mês futuro - aceitar qualquer mês/ano solicitado
        Instant inicio = DateRangeUtils.inicioDoMes(y, m, zone);
        Instant fimExclusivo = DateRangeUtils.fimDoMesExclusivo(y, m, zone);

        List<ComunicacaoModel> registros = repository
                .findAllByCreatedAtBetween(inicio, fimExclusivo);

        if (registros.isEmpty()) {
            log.info("Nenhum registro encontrado para {}/{}", m, y);
            return new MetricsMensaisDTO(inicio, fimExclusivo, y, m, 0.0, "Sem nível", "Sem resultado");
        }

        double somaMedias = 0.0;
        int registrosValidos = 0;
        int registrosInvalidos = 0;

        // Para calcular resultado mais frequente
        var frequenciasOrientacoes = new java.util.HashMap<Integer, Integer>();
        var frequenciasComunicacao = new java.util.HashMap<Integer, Integer>();
        var frequenciasInformacoes = new java.util.HashMap<Integer, Integer>();
        var frequenciasClareza = new java.util.HashMap<Integer, Integer>();

        for (ComunicacaoModel r : registros) {
            if (r.getOrientacoesClaras() != null &&
                    r.getComunicacaoAberta() != null &&
                    r.getInformacoesEficientes() != null &&
                    r.getClarezaMetas() != null) {

                double medDia = media(List.of(
                        r.getOrientacoesClaras(),
                        r.getComunicacaoAberta(),
                        r.getInformacoesEficientes(),
                        r.getClarezaMetas()
                ));
                somaMedias += medDia;
                registrosValidos++;

                // Contar frequências para cada campo
                contarFrequencia(frequenciasOrientacoes, r.getOrientacoesClaras());
                contarFrequencia(frequenciasComunicacao, r.getComunicacaoAberta());
                contarFrequencia(frequenciasInformacoes, r.getInformacoesEficientes());
                contarFrequencia(frequenciasClareza, r.getClarezaMetas());
            } else {
                registrosInvalidos++;
            }
        }

        if (registrosValidos == 0) {
            log.warn("Todos os {} registros encontrados para {}/{} possuem dados inválidos",
                    registros.size(), m, y);
            return new MetricsMensaisDTO(inicio, fimExclusivo, y, m, 0.0, "Sem Dados", "Sem resultado");
        }

        double mediaMensal = round2(somaMedias / registrosValidos);
        String nivel = classificar(mediaMensal);
        String resultado = calcularResultadoMaisFrequente(
            frequenciasOrientacoes, frequenciasComunicacao,
            frequenciasInformacoes, frequenciasClareza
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

        List<ComunicacaoModel> registros = repository
                .findAllByCreatedAtBetween(inicioAno, fimAno);

        if (registros.isEmpty()) {
            log.info("Nenhum registro encontrado para o ano {}", y);
            return new MetricsMensaisDTO(inicioAno, fimAno, y, 0, 0.0, "Sem Dados", "Sem resultado");
        }

        double somaMedias = 0.0;
        int registrosValidos = 0;
        int registrosInvalidos = 0;

        for (ComunicacaoModel r : registros) {
            if (r.getOrientacoesClaras() != null &&
                    r.getComunicacaoAberta() != null &&
                    r.getInformacoesEficientes() != null &&
                    r.getClarezaMetas() != null) {

                double medDia = media(List.of(
                        r.getOrientacoesClaras(),
                        r.getComunicacaoAberta(),
                        r.getInformacoesEficientes(),
                        r.getClarezaMetas()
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
            return new MetricsMensaisDTO(inicioAno, fimAno, y, 0, 0.0, "Sem Dados", "Sem resultado");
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
            java.util.Map<Integer, Integer> frequenciasOrientacoes,
            java.util.Map<Integer, Integer> frequenciasComunicacao,
            java.util.Map<Integer, Integer> frequenciasInformacoes,
            java.util.Map<Integer, Integer> frequenciasClareza) {

        var frequenciasGerais = new java.util.HashMap<Integer, Integer>();

        consolidarFrequencias(frequenciasGerais, frequenciasOrientacoes);
        consolidarFrequencias(frequenciasGerais, frequenciasComunicacao);
        consolidarFrequencias(frequenciasGerais, frequenciasInformacoes);
        consolidarFrequencias(frequenciasGerais, frequenciasClareza);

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

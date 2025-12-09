// src/main/java/br/com/softtek/challengersofttek/service/SinalDeAlertaService.java
package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.config.AnonContext;
import br.com.softtek.challengersofttek.dto.metrics.SinaisAlertaMensaisDTO;
import br.com.softtek.challengersofttek.helpers.DateRangeUtils;
import br.com.softtek.challengersofttek.model.SinalDeAlertaModel;
import br.com.softtek.challengersofttek.repository.SinalDeAlertaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class SinalDeAlertaService {

    private final SinalDeAlertaRepository repository;
    private final AnonContext anon;
    private final AuditLogService auditLogService;
    private final ZoneId zone = ZoneId.systemDefault();


    public SinalDeAlertaModel salvar(SinalDeAlertaModel registro) {
        log.info("Iniciando salvar(SinalDeAlertaModel) com registro: {}", registro);
        final String anonId = anon.currentAnonUserId();
        if (registro.getUsuarioAnonimoId() == null) {
            if (anonId != null) {
                registro.setUsuarioAnonimoId(anonId);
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
        auditLogService.logSave(
                registro.getUsuarioAnonimoId(),
                "CREATE",
                "SinalDeAlerta",
                null,
                null,
                registro
        );
        return repository.save(registro);
    }

    public Optional<SinalDeAlertaModel> buscarPorId(String id) {
        return repository.findById(id);
    }

    public Page<SinalDeAlertaModel> listar(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<SinalDeAlertaModel> listarPorUsuario(String usuarioAnonimoId, Pageable pageable) {
        return repository.findAllByUsuarioAnonimoId(usuarioAnonimoId, pageable);
    }


    public void deletar(String id) {
        SinalDeAlertaModel old = repository.findById(id).orElse(null);
        repository.delete(old);
        auditLogService.logSave(
                old.getUsuarioAnonimoId(),
                "DELETE",
                "SinalDeAlerta",
                id,
                old,
                null
        );
    }

    public SinalDeAlertaModel atualizar(String id, SinalDeAlertaModel registroAtualizado) {
        log.info("Iniciando atualizar(String, SinalDeAlertaModel) com id: {}, registro: {}", id, registroAtualizado);

        SinalDeAlertaModel registroExistente = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sinal de alerta não encontrado com id: " + id));

        SinalDeAlertaModel estadoAnterior = new SinalDeAlertaModel();
        estadoAnterior.setId(registroExistente.getId());
        estadoAnterior.setSintoma(registroExistente.getSintoma());
        estadoAnterior.setSaudeMental(registroExistente.getSaudeMental());
        estadoAnterior.setUsuarioAnonimoId(registroExistente.getUsuarioAnonimoId());
        estadoAnterior.setCreatedAt(registroExistente.getCreatedAt());
        estadoAnterior.setUpdatedAt(registroExistente.getUpdatedAt());

        registroExistente.setSintoma(registroAtualizado.getSintoma());
        registroExistente.setSaudeMental(registroAtualizado.getSaudeMental());

        SinalDeAlertaModel registroSalvo = repository.save(registroExistente);

        auditLogService.logSave(
                anon.currentAnonUserId(),
                "UPDATE",
                "SinalDeAlerta",
                id,
                estadoAnterior,
                registroSalvo
        );

        log.info("Sinal de alerta atualizado com sucesso: {}", registroSalvo);
        return registroSalvo;
    }

    // ===== MÉTRICAS MENSAIS =====
    public SinaisAlertaMensaisDTO metricsDoMes(Integer ano, Integer mes) {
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

        List<SinalDeAlertaModel> regs = repository.findAllByCreatedAtBetween(inicio, fimExclusivo);

        log.info("SINAIS metrics para {}/{}: {} registros encontrados", m, y, regs.size());

        var sintomas = calcularMediaComResultado(regs, r -> nz(r.getSintoma()), "sintomas");
        var prod = calcularMediaComResultado(regs, r -> nz(r.getSaudeMental()), "saude");

        return new SinaisAlertaMensaisDTO(inicio, fimExclusivo, y, m, sintomas, prod);
    }

    // ===== MÉTRICAS ANUAIS =====
    private SinaisAlertaMensaisDTO calcularMetricasAnuais(Integer ano) {
        ZonedDateTime now = ZonedDateTime.now(zone);
        int y = (ano == null ? now.getYear() : ano);

        // Remover verificação de ano futuro - aceitar qualquer ano solicitado
        Instant inicioAno = DateRangeUtils.inicioDoMes(y, 1, zone);
        Instant fimAno = DateRangeUtils.inicioDoMes(y + 1, 1, zone);

        List<SinalDeAlertaModel> regs = repository.findAllByCreatedAtBetween(inicioAno, fimAno);

        log.info("SINAIS metrics anual para {}: {} registros encontrados", y, regs.size());

        var sintomas = calcularMediaSimples(regs, r -> nz(r.getSintoma()));
        var prod = calcularMediaSimples(regs, r -> nz(r.getSaudeMental()));

        return new SinaisAlertaMensaisDTO(inicioAno, fimAno, y, 0, sintomas, prod);
    }

    // ===== Calculador simplificado =====
    private SinaisAlertaMensaisDTO.QuestionMetrics calcularMediaSimples(
            List<SinalDeAlertaModel> regs,
            java.util.function.ToIntFunction<SinalDeAlertaModel> getter) {

        double somaValores = 0.0;
        int count = 0;

        for (var r : regs) {
            int valor = getter.applyAsInt(r);
            if (valor > 0) {  // apenas valores válidos
                somaValores += valor;
                count++;
            }
        }

        double media = count == 0 ? 0.0 : round2(somaValores / count);
        String nivel = nivelPorMedia(media);

        return new SinaisAlertaMensaisDTO.QuestionMetrics(media, nivel, "Sem resultado");
    }

    private SinaisAlertaMensaisDTO.QuestionMetrics calcularMediaComResultado(
            List<SinalDeAlertaModel> regs,
            java.util.function.ToIntFunction<SinalDeAlertaModel> getter,
            String tipo) {

        double somaValores = 0.0;
        int count = 0;

        // Para cálculo de resultado mais frequente
        var frequencias = new java.util.HashMap<Integer, Integer>();

        for (var r : regs) {
            int valor = getter.applyAsInt(r);
            if (valor > 0) {  // apenas valores válidos
                somaValores += valor;
                count++;

                // Contar frequência de cada valor
                frequencias.put(valor, frequencias.getOrDefault(valor, 0) + 1);
            }
        }

        double media = count == 0 ? 0.0 : round2(somaValores / count);
        String nivel = nivelPorMedia(media);

        // Determinar resultado mais frequente
        String resultado = calcularResultadoMaisFrequente(frequencias, tipo);

        return new SinaisAlertaMensaisDTO.QuestionMetrics(media, nivel, resultado);
    }

    private String calcularResultadoMaisFrequente(java.util.Map<Integer, Integer> frequencias, String tipo) {
        if (frequencias.isEmpty()) return "Sem resultado";

        // Encontrar o valor mais frequente
        int valorMaisFrequente = frequencias.entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse(0);

        if (valorMaisFrequente == 0) return "Sem resultado";

        // Converter código para texto baseado no tipo
        if ("sintomas".equals(tipo)) {
            return switch (valorMaisFrequente) {
                case 1 -> "Nunca";
                case 2 -> "Raramente";
                case 3 -> "Às vezes";
                case 4 -> "Frequentemente";
                case 5 -> "Sempre";
                default -> "Sem resultado";
            };
        } else if ("saude".equals(tipo)) {
            return switch (valorMaisFrequente) {
                case 1 -> "Nunca";
                case 2 -> "Raramente";
                case 3 -> "Às vezes";
                case 4 -> "Frequentemente";
                case 5 -> "Sempre";
                default -> "Sem resultado";
            };
        }

        return "Sem resultado";
    }

    private static String nivelPorMedia(double media) {
        if (media == 0.0) return "Sem nível";    // sem dados conforme padrão

        // Converter média (1-5) para porcentagem (0-100%)
        double porcentagem = ((media - 1) / 4.0) * 100.0;

        if (porcentagem <= 20.0) return "Muito Leve";     // 0-20%
        else if (porcentagem <= 40.0) return "Leve";      // 21-40%
        else if (porcentagem <= 60.0) return "Média";     // 41-60%
        else if (porcentagem <= 80.0) return "Alta";      // 61-80%
        else return "Muito Alta";                          // 81-100%
    }

    // ===== Helpers =====
    private static int nz(Integer v) {
        return v == null ? 0 : v;
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
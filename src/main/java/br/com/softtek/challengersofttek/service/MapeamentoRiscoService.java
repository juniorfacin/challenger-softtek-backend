// src/main/java/br/com/softtek/challengersofttek/service/MapeamentoRiscoService.java
package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.config.AnonContext;
import br.com.softtek.challengersofttek.dto.metrics.MapeamentoRiscoMensalDTO;
import br.com.softtek.challengersofttek.helpers.DateRangeUtils;
import br.com.softtek.challengersofttek.model.MapeamentoRiscoModel;
import br.com.softtek.challengersofttek.repository.MapeamentoRiscoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MapeamentoRiscoService {

    private final MapeamentoRiscoRepository repository;
    private final AnonContext anon;
    private final AuditLogService auditLogService;
    private final ZoneId zone = ZoneId.systemDefault();

    public MapeamentoRiscoModel salvar(MapeamentoRiscoModel registro) {
        final String anonId = anon.currentAnonUserId();
        if (registro.getUsuarioAnonimoId() == null) {
            if (anonId != null) registro.setUsuarioAnonimoId(anonId);
            else throw new IllegalStateException("X-Anon-Token obrigatório");
        }

        LocalDate hoje = LocalDate.now(zone);
        Instant inicioDia = hoje.atStartOfDay(zone).toInstant();
        Instant fimDia    = hoje.plusDays(1).atStartOfDay(zone).toInstant();

        repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
                registro.getUsuarioAnonimoId(), inicioDia, fimDia
        ).ifPresent(x -> { throw new IllegalStateException("Já existe um registro para hoje"); });

        MapeamentoRiscoModel salvo = repository.save(registro);
        auditLogService.logSave(
            registro.getUsuarioAnonimoId(),
            "CREATE",
            "MapeamentoRisco",
            salvo.getId(),
            null,
            salvo
        );
        return salvo;
    }

    public Page<MapeamentoRiscoModel> listar(Pageable p) {
        Page<MapeamentoRiscoModel> page = repository.findAll(p);
        return page;
    }

    public Page<MapeamentoRiscoModel> listarPorUsuario(String anonId, Pageable p){
        Page<MapeamentoRiscoModel> page = repository.findAllByUsuarioAnonimoId(anonId, p);
        return page;
    }

    public Optional<MapeamentoRiscoModel> buscarPorId(String id){
        Optional<MapeamentoRiscoModel> opt = repository.findById(id);
        return opt;
    }

    public void deletar(String id){
        MapeamentoRiscoModel old = repository.findById(id).orElse(null);
        repository.deleteById(id);
        auditLogService.logSave(
            anon.currentAnonUserId(),
            "DELETE",
            "MapeamentoRisco",
            id,
            old,
            null
        );
    }

    public MapeamentoRiscoModel atualizar(String id, MapeamentoRiscoModel registroAtualizado) {
        log.info("Iniciando atualizar(String, MapeamentoRiscoModel) com id: {}, registro: {}", id, registroAtualizado);

        MapeamentoRiscoModel registroExistente = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mapeamento de risco não encontrado com id: " + id));

        MapeamentoRiscoModel estadoAnterior = new MapeamentoRiscoModel();
        estadoAnterior.setId(registroExistente.getId());
        estadoAnterior.setEmojiDoDia(registroExistente.getEmojiDoDia());
        estadoAnterior.setSentimentoHoje(registroExistente.getSentimentoHoje());
        estadoAnterior.setUsuarioAnonimoId(registroExistente.getUsuarioAnonimoId());
        estadoAnterior.setCreatedAt(registroExistente.getCreatedAt());
        estadoAnterior.setUpdatedAt(registroExistente.getUpdatedAt());

        registroExistente.setEmojiDoDia(registroAtualizado.getEmojiDoDia());
        registroExistente.setSentimentoHoje(registroAtualizado.getSentimentoHoje());

        MapeamentoRiscoModel registroSalvo = repository.save(registroExistente);

        auditLogService.logSave(
                anon.currentAnonUserId(),
                "UPDATE",
                "MapeamentoRisco",
                id,
                estadoAnterior,
                registroSalvo
        );

        log.info("Mapeamento de risco atualizado com sucesso: {}", registroSalvo);
        return registroSalvo;
    }

    public MapeamentoRiscoMensalDTO metricsDoMes(Integer ano, Integer mes) {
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
            // Ambos fornecidos: usar valores específicos
            y = ano;
            m = mes;
            log.info("Parâmetros específicos fornecidos: {}/{}", m, y);
        }

        // Remover verificação de mês futuro - aceitar qualquer mês/ano solicitado
        Instant inicio = DateRangeUtils.inicioDoMes(y, m, zone);
        Instant fimExclusivo = DateRangeUtils.fimDoMesExclusivo(y, m, zone);

        // Buscar todos os registros do período, não apenas do usuário específico
        List<MapeamentoRiscoModel> regs =
                repository.findAllByCreatedAtBetween(inicio, fimExclusivo);

        log.info("RISCO metrics mensal para {}/{}: {} registros encontrados", m, y, regs.size());

        var emoji = distribEmoji(regs, r -> nz(r.getEmojiDoDia()));
        var senti = distribSentimento(regs, r -> nz(r.getSentimentoHoje()));

        return new MapeamentoRiscoMensalDTO(inicio, fimExclusivo, y, m, emoji, senti);
    }

    // ===== MÉTRICAS ANUAIS =====
    private MapeamentoRiscoMensalDTO calcularMetricasAnuais(Integer ano) {
        ZonedDateTime now = ZonedDateTime.now(zone);
        int y = (ano == null ? now.getYear() : ano);

        if (y > now.getYear()) {
            log.warn("Solicitado ano futuro {}, usando ano anterior", y);
            y = now.getYear() - 1;
        }

        Instant inicioAno = DateRangeUtils.inicioDoMes(y, 1, zone);
        Instant fimAno = DateRangeUtils.inicioDoMes(y + 1, 1, zone);

        List<MapeamentoRiscoModel> regs =
                repository.findAllByCreatedAtBetween(inicioAno, fimAno);

        log.info("RISCO metrics anual para {}: {} registros encontrados", y, regs.size());

        var emoji = distribEmoji(regs, r -> nz(r.getEmojiDoDia()));
        var senti = distribSentimento(regs, r -> nz(r.getSentimentoHoje()));

        return new MapeamentoRiscoMensalDTO(inicioAno, fimAno, y, 0, emoji, senti);
    }

    private MapeamentoRiscoMensalDTO.EmojiMetrics distribEmoji(
            List<MapeamentoRiscoModel> regs,
            java.util.function.ToIntFunction<MapeamentoRiscoModel> getter
    ) {
        double somaValores = 0.0;
        int count = 0;

        for (var r : regs) {
            int valor = getter.applyAsInt(r);
            if (valor > 0) {  // apenas valores válidos
                somaValores += valor;
                count++;
            }
        }

        double mediaMensal = count == 0 ? 0.0 : round2(somaValores / count);
        String nivel = nivelPorMedia(mediaMensal);
        String resultado = calcularResultadoEmoji(regs);

        return new MapeamentoRiscoMensalDTO.EmojiMetrics(mediaMensal, nivel, resultado);
    }

    private MapeamentoRiscoMensalDTO.SentimentoMetrics distribSentimento(
            List<MapeamentoRiscoModel> regs,
            java.util.function.ToIntFunction<MapeamentoRiscoModel> getter
    ) {
        double somaValores = 0.0;
        int count = 0;

        for (var r : regs) {
            int valor = getter.applyAsInt(r);
            if (valor > 0) {
                somaValores += valor;
                count++;
            }
        }

        double mediaMensal = count == 0 ? 0.0 : round2(somaValores / count);
        String nivel = nivelPorMedia(mediaMensal);
        String resultado = calcularResultadoSentimento(regs);

        return new MapeamentoRiscoMensalDTO.SentimentoMetrics(mediaMensal, nivel, resultado);
    }

    // Métodos para calcular o resultado mais frequente
    private String calcularResultadoEmoji(List<MapeamentoRiscoModel> regs) {
        if (regs.isEmpty()) return "Sem resultados";

        // Mapeamento de códigos para nomes dos emojis
        java.util.Map<Integer, String> emojiMap = java.util.Map.of(
            1, "Alegre",
            2, "Triste",
            3, "Cansado",
            4, "Ansioso",
            5, "Medo",
            6, "Raiva"
        );

        // Contar frequência de cada emoji
        java.util.Map<String, Integer> frequencia = new java.util.HashMap<>();

        for (var reg : regs) {
            Integer emojiCodigo = reg.getEmojiDoDia();
            if (emojiCodigo != null && emojiCodigo > 0) {
                String emojiNome = emojiMap.get(emojiCodigo);
                if (emojiNome != null) {
                    frequencia.put(emojiNome, frequencia.getOrDefault(emojiNome, 0) + 1);
                }
            }
        }

        if (frequencia.isEmpty()) return "Sem resultados";

        // Encontrar o emoji mais frequente
        return frequencia.entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("Sem resultados");
    }

    private String calcularResultadoSentimento(List<MapeamentoRiscoModel> regs) {
        if (regs.isEmpty()) return "Sem resultados";

        // Mapeamento de códigos para nomes dos sentimentos
        java.util.Map<Integer, String> sentimentoMap = java.util.Map.of(
            1, "Motivado",
            2, "Animado",
            3, "Satisfeito",
            4, "Cansado",
            5, "Preocupado",
            6, "Estressado"
        );

        // Contar frequência de cada sentimento
        java.util.Map<String, Integer> frequencia = new java.util.HashMap<>();

        for (var reg : regs) {
            Integer sentimentoCodigo = reg.getSentimentoHoje();
            if (sentimentoCodigo != null && sentimentoCodigo > 0) {
                String sentimentoNome = sentimentoMap.get(sentimentoCodigo);
                if (sentimentoNome != null) {
                    frequencia.put(sentimentoNome, frequencia.getOrDefault(sentimentoNome, 0) + 1);
                }
            }
        }

        if (frequencia.isEmpty()) return "Sem resultados";

        // Encontrar o sentimento mais frequente
        return frequencia.entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("Sem resultados");
    }

    private static int nz(Integer v){ return v == null ? 0 : v; }

    private static double pct(long v, double tot){
        return Math.round((v/tot)*10000.0)/100.0;
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static String modo(String[] labels, long[] counts){
        long max = 0;
        for (long c : counts) max = Math.max(max, c);
        if (max == 0) return "-";
        var tops = new java.util.ArrayList<String>();
        for (int i=0;i<labels.length;i++) if (counts[i]==max) tops.add(labels[i]);
        return String.join("/", tops);
    }

    private static String nivelPorMedia(double media) {
        if (media == 0.0) return "Sem nível";

        double porcentagem = ((media - 1) / 5.0) * 100.0;

        if (porcentagem <= 25.0) return "Neutro";
        else if (porcentagem <= 50.0) return "Leve";
        else if (porcentagem <= 75.0) return "Moderado";
        else return "Agudo";
    }

    private static String nivelEmoji(String resultado){
        if ("-".equals(resultado)) return "Neutro";

        int scorePositivo = 0;
        int scoreNegativo = 0;

        for (String r : resultado.split("/")) {
            r = r.trim();
            switch (r) {
                case "Alegre" -> scorePositivo += 1;
                case "Triste", "Cansado" -> scoreNegativo += 2;
                case "Ansioso", "Medo", "Raiva" -> scoreNegativo += 3;
            }
        }

        if (scorePositivo > scoreNegativo) {
            return "Leve";
        }

        if (scoreNegativo <= 2) return "Leve";
        else if (scoreNegativo <= 4) return "Moderado";
        else return "Agudo";
    }

    private static String nivelSentimento(String resultado){
        if ("-".equals(resultado)) return "Neutro";

        int scorePositivo = 0;
        int scoreNegativo = 0;

        for (String r : resultado.split("/")) {
            r = r.trim();
            switch (r) {
                case "Motivado", "Animado", "Satisfeito" -> scorePositivo += 1;
                case "Cansado", "Preocupado" -> scoreNegativo += 2;
                case "Estressado" -> scoreNegativo += 3;
            }
        }

        if (scorePositivo > scoreNegativo) {
            return "Leve";
        }

        if (scoreNegativo <= 2) return "Leve";
        else if (scoreNegativo <= 4) return "Moderado";
        else return "Agudo";
    }
}

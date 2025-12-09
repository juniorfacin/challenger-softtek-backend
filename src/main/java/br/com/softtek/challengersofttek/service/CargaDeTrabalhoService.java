package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.config.AnonContext;
import br.com.softtek.challengersofttek.dto.metrics.CargaTrabalhoMensaisDTO;
import br.com.softtek.challengersofttek.helpers.DateRangeUtils;
import br.com.softtek.challengersofttek.model.CargaDeTrabalhoModel;
import br.com.softtek.challengersofttek.repository.CargaDeTrabalhoRepository;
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

@Service
@RequiredArgsConstructor
@Slf4j
public class CargaDeTrabalhoService {

    private final CargaDeTrabalhoRepository repository;
    private final AnonContext anon;
    private final AuditLogService auditLogService;
    private final ZoneId zone = ZoneId.systemDefault();

    public CargaDeTrabalhoModel salvar(CargaDeTrabalhoModel registro) {
        log.info("Iniciando salvar(CargaDeTrabalhoModel) com registro: {}", registro);
        final String anonId = anon.currentAnonUserId();
        if (registro.getUsuarioAnonimoId() == null) {
            if (anonId != null) registro.setUsuarioAnonimoId(anonId);
            else {
                log.error("X-Anon-Token obrigatório não informado");
                throw new IllegalStateException("X-Anon-Token obrigatório");
            }
        }
        LocalDate hoje = LocalDate.now(zone);
        Instant inicioDia = hoje.atStartOfDay(zone).toInstant();
        Instant fimDia = hoje.plusDays(1).atStartOfDay(zone).toInstant();
        repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
                registro.getUsuarioAnonimoId(), inicioDia, fimDia
        ).ifPresent(x -> {
            log.error("Já existe um registro para hoje para o usuário: {}", registro.getUsuarioAnonimoId());
            throw new IllegalStateException("Já existe um registro para hoje");
        });
        auditLogService.logSave(
                registro.getUsuarioAnonimoId(),
                "CREATE",
                "CargaDeTrabalho",
                null,
                null,
                registro
        );
        return repository.save(registro);
    }

    public Page<CargaDeTrabalhoModel> listar(Pageable pageable) {
        log.info("Iniciando listar(Pageable) com pageable: {}", pageable);
        return repository.findAll(pageable);
    }

    public Page<CargaDeTrabalhoModel> listarPorUsuario(String usuarioAnonimoId, Pageable pageable) {
        log.info("Iniciando listarPorUsuario(String, Pageable) com usuarioAnonimoId: {}", usuarioAnonimoId);
        return repository.findAllByUsuarioAnonimoId(usuarioAnonimoId, pageable);
    }

    public java.util.Optional<CargaDeTrabalhoModel> buscarPorId(String id) {
        log.info("Iniciando buscarPorId(String) com id: {}", id);
        return repository.findById(id);
    }

    public CargaDeTrabalhoModel atualizar(String id, CargaDeTrabalhoModel registroAtualizado) {
        log.info("Iniciando atualizar(String, CargaDeTrabalhoModel) com id: {}, registro: {}", id, registroAtualizado);

        CargaDeTrabalhoModel registroExistente = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Registro não encontrado com id: " + id));

        CargaDeTrabalhoModel estadoAnterior = new CargaDeTrabalhoModel();
        estadoAnterior.setId(registroExistente.getId());
        estadoAnterior.setAvaliacaoCarga(registroExistente.getAvaliacaoCarga());
        estadoAnterior.setImpactoQualidadeVida(registroExistente.getImpactoQualidadeVida());
        estadoAnterior.setHorasExtras(registroExistente.getHorasExtras());
        estadoAnterior.setUsuarioAnonimoId(registroExistente.getUsuarioAnonimoId());
        estadoAnterior.setCreatedAt(registroExistente.getCreatedAt());
        estadoAnterior.setUpdatedAt(registroExistente.getUpdatedAt());

        registroExistente.setAvaliacaoCarga(registroAtualizado.getAvaliacaoCarga());
        registroExistente.setImpactoQualidadeVida(registroAtualizado.getImpactoQualidadeVida());
        registroExistente.setHorasExtras(registroAtualizado.getHorasExtras());

        CargaDeTrabalhoModel registroSalvo = repository.save(registroExistente);

        auditLogService.logSave(
                anon.currentAnonUserId(),
                "UPDATE",
                "CargaDeTrabalho",
                id,
                estadoAnterior,
                registroSalvo
        );

        log.info("Registro atualizado com sucesso: {}", registroSalvo);
        return registroSalvo;
    }

    public void deletar(String id) {
        log.info("Iniciando deletar(String) com id: {}", id);
        CargaDeTrabalhoModel old = repository.findById(id).orElse(null);
        repository.deleteById(id);
        auditLogService.logSave(
                anon.currentAnonUserId(),
                "DELETE",
                "CargaDeTrabalho",
                id,
                old,
                null
        );
    }

    // ===== MÉTRICAS MENSAIS =====
    public CargaTrabalhoMensaisDTO metricsDoMes(Integer ano, Integer mes) {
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

        List<CargaDeTrabalhoModel> regs = repository.findAllByCreatedAtBetween(inicio, fimExclusivo);

        log.info("CARGA metrics para {}/{}: {} registros encontrados", m, y, regs.size());

        var avaliacao = calcularMediaComResultado(regs, r -> nz(r.getAvaliacaoCarga()), "avaliacao");
        var afeta = calcularMediaComResultado(regs, r -> nz(r.getImpactoQualidadeVida()), "frequencia");
        var fora = calcularMediaComResultado(regs, r -> nz(r.getHorasExtras()), "frequencia");

        return new CargaTrabalhoMensaisDTO(inicio, fimExclusivo, y, m,
                new CargaTrabalhoMensaisDTO.WorkloadMetrics(avaliacao.media, avaliacao.nivel, avaliacao.resultado),
                new CargaTrabalhoMensaisDTO.FreqMetrics(afeta.media, afeta.nivel, afeta.resultado),
                new CargaTrabalhoMensaisDTO.FreqMetrics(fora.media, fora.nivel, fora.resultado));
    }

    // ===== MÉTRICAS ANUAIS =====
    private CargaTrabalhoMensaisDTO calcularMetricasAnuais(Integer ano) {
        ZonedDateTime now = ZonedDateTime.now(zone);
        int y = (ano == null ? now.getYear() : ano);

        Instant inicioAno = DateRangeUtils.inicioDoMes(y, 1, zone);
        Instant fimAno = DateRangeUtils.inicioDoMes(y + 1, 1, zone);

        List<CargaDeTrabalhoModel> regs = repository.findAllByCreatedAtBetween(inicioAno, fimAno);

        log.info("CARGA metrics anual para {}: {} registros encontrados", y, regs.size());

        var avaliacao = calcularMediaSimples(regs, r -> nz(r.getAvaliacaoCarga()));
        var afeta = calcularMediaSimples(regs, r -> nz(r.getImpactoQualidadeVida()));
        var fora = calcularMediaSimples(regs, r -> nz(r.getHorasExtras()));

        return new CargaTrabalhoMensaisDTO(inicioAno, fimAno, y, 0,
                new CargaTrabalhoMensaisDTO.WorkloadMetrics(avaliacao.media, avaliacao.nivel, avaliacao.resultado),
                new CargaTrabalhoMensaisDTO.FreqMetrics(afeta.media, afeta.nivel, afeta.resultado),
                new CargaTrabalhoMensaisDTO.FreqMetrics(fora.media, fora.nivel, fora.resultado));
    }

    private record MediaNivel(double media, String nivel, String resultado) {}

    private MediaNivel calcularMediaSimples(
            List<CargaDeTrabalhoModel> regs,
            java.util.function.ToIntFunction<CargaDeTrabalhoModel> getter) {

        double somaValores = 0.0;
        int count = 0;

        for (var r : regs) {
            int valor = getter.applyAsInt(r);
            if (valor > 0) {
                somaValores += valor;
                count++;
            }
        }

        double media = count == 0 ? 0.0 : round2(somaValores / count);
        String nivel = nivelPorMedia(media);

        return new MediaNivel(media, nivel, "Sem resultado");
    }

    private MediaNivel calcularMediaComResultado(
            List<CargaDeTrabalhoModel> regs,
            java.util.function.ToIntFunction<CargaDeTrabalhoModel> getter,
            String tipo) {

        double somaValores = 0.0;
        int count = 0;

        var frequencias = new java.util.HashMap<Integer, Integer>();

        for (var r : regs) {
            int valor = getter.applyAsInt(r);
            if (valor > 0) {
                somaValores += valor;
                count++;

                frequencias.put(valor, frequencias.getOrDefault(valor, 0) + 1);
            }
        }

        double media = count == 0 ? 0.0 : round2(somaValores / count);
        String nivel = nivelPorMedia(media);

        String resultado = calcularResultadoMaisFrequente(frequencias, tipo);

        return new MediaNivel(media, nivel, resultado);
    }

    private String calcularResultadoMaisFrequente(java.util.Map<Integer, Integer> frequencias, String tipo) {
        if (frequencias.isEmpty()) return "Sem resultado";

        int valorMaisFrequente = frequencias.entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse(0);

        if (valorMaisFrequente == 0) return "Sem resultado";

        // Converter código para texto baseado no tipo
        if ("avaliacao".equals(tipo)) {
            return switch (valorMaisFrequente) {
                case 1 -> "Muito Leve";
                case 2 -> "Leve";
                case 3 -> "Média";
                case 4 -> "Alta";
                case 5 -> "Muito Alta";
                default -> "Sem resultado";
            };
        } else if ("frequencia".equals(tipo)) {
            return switch (valorMaisFrequente) {
                case 1 -> "Não";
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
        if (media == 0.0) return "Sem nível";

        // Converter média (1-5) para porcentagem (0-100%)
        double porcentagem = ((media - 1) / 4.0) * 100.0;

        if (porcentagem <= 20.0) return "Muito Leve";     // 0-20%
        else if (porcentagem <= 40.0) return "Leve";      // 21-40%
        else if (porcentagem <= 60.0) return "Média";     // 41-60%
        else if (porcentagem <= 80.0) return "Alta";      // 61-80%
        else return "Muito Alta";                          // 81-100%
    }

    // ===== Helpers (iguais ao padrão que você já usa) =====
    private static int nz(Integer v) {
        return v == null ? 0 : v;
    }

    private static String modoCarga(long ml, long l, long me, long a, long ma) {
        long max = Math.max(Math.max(Math.max(Math.max(ml, l), me), a), ma);
        if (max == 0) return "-";
        var tops = new java.util.ArrayList<String>();
        if (ml == max) tops.add("Muito Leve");
        if (l == max) tops.add("Leve");
        if (me == max) tops.add("Média");
        if (a == max) tops.add("Alta");
        if (ma == max) tops.add("Muito Alta");
        return String.join("/", tops);
    }

    private static String modoFreq(long n, long r, long a, long f, long s) {
        long max = Math.max(Math.max(Math.max(Math.max(n, r), a), f), s);
        if (max == 0) return "-";
        var tops = new java.util.ArrayList<String>();
        if (n == max) tops.add("Não");
        if (r == max) tops.add("Raramente");
        if (a == max) tops.add("Às vezes");
        if (f == max) tops.add("Frequentemente");
        if (s == max) tops.add("Sempre");
        return String.join("/", tops);
    }

    private static String intensidadeFromModo(String modo) {
        if (modo.equals("-")) return "-";
        int max = 0;
        for (String x : modo.split("/")) {
            max = Math.max(max, switch (x.trim()) {
                case "Não" -> 1;
                case "Raramente" -> 2;
                case "Às vezes" -> 3;
                case "Frequentemente" -> 4;
                case "Sempre" -> 5;
                default -> 0;
            });
        }
        return switch (max) {
            case 1 -> "Muito Leve";
            case 2 -> "Leve";
            case 3 -> "Média";
            case 4 -> "Alta";
            case 5 -> "Muito Alta";
            default -> "-";
        };
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}

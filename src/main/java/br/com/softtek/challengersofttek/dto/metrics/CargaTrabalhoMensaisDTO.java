// src/main/java/br/com/softtek/challengersofttek/dto/metrics/CargaTrabalhoMensaisDTO.java
package br.com.softtek.challengersofttek.dto.metrics;

import java.time.Instant;

public record CargaTrabalhoMensaisDTO(
        Instant inicioPeriodo,
        Instant fimPeriodo,
        int ano,
        int mes,
        WorkloadMetrics avaliacaoCarga,
        FreqMetrics afetaQualidade,
        FreqMetrics foraHorario
) {
    public static record WorkloadMetrics(
            double mediaMensal,
            String nivel,
            String resultado
    ) {}

    public static record FreqMetrics(
            double mediaMensal,
            String nivel,
            String resultado
    ) {}
}

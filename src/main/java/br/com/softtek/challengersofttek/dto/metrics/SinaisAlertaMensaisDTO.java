package br.com.softtek.challengersofttek.dto.metrics;

import java.time.Instant;

public record SinaisAlertaMensaisDTO(
        Instant inicioPeriodo,
        Instant fimPeriodo,
        int ano,
        int mes,
        QuestionMetrics sintomas,
        QuestionMetrics produtividade
) {
    public static record QuestionMetrics(
            double mediaMensal,
            String nivel,
            String resultado
    ) {}
}
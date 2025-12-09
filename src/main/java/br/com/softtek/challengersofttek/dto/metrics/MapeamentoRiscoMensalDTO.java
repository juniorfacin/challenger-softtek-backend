package br.com.softtek.challengersofttek.dto.metrics;

import java.time.Instant;

public record MapeamentoRiscoMensalDTO(
        Instant inicioPeriodo,
        Instant fimPeriodo,
        int ano,
        int mes,
        EmojiMetrics emoji,
        SentimentoMetrics sentimento
) {
    public static record EmojiMetrics(
            double mediaMensal,
            String nivel,
            String resultado
    ) {}

    public static record SentimentoMetrics(
            double mediaMensal,
            String nivel,
            String resultado
    ) {}
}

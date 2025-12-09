package br.com.softtek.challengersofttek.dto.metrics;
import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class MetricsMensaisDTO {
    private Instant inicioMes;
    private Instant fimMes;
    private int ano;
    private int mes;
    private Double mediaMensal;
    private String nivel;
    private String resultado;
}
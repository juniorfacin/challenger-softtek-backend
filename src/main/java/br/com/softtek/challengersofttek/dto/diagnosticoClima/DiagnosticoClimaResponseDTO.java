package br.com.softtek.challengersofttek.dto.diagnosticoClima;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class DiagnosticoClimaResponseDTO {
    private String id;
    private Integer relacionamentoChefe;
    private Integer relacionamentoColegas;
    private Integer tratadoComRespeito;
    private Integer relacionamentoSaudavel;
    private Integer liberdadeExpressao;
    private Integer sentirseAcolhido;
    private Integer espiritCooperacao;
    private Double media;
    private String classificacao;
    private String usuarioAnonimoId;
    private Instant createdAt;
    private Instant updatedAt;
}
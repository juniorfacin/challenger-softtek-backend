package br.com.softtek.challengersofttek.dto.relacaoLideranca;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class RelacaoLiderancaResponseDTO {
    private String id;

    private Integer interesseBemEstar;
    private Integer disponivelParaOuvir;
    private Integer confortoParaReportar;
    private Integer reconheceEntregas;
    private Integer confiancaTransparencia;
    private String usuarioAnonimoId;
    private Double media;          
    private String classificacao;   // "Atenção" | "Zona de Alerta" | "Ambiente Saudável"    
    private Instant createdAt;
    private Instant updatedAt;
}

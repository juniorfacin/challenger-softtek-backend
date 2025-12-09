package br.com.softtek.challengersofttek.dto.comunicacao;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class ComunicacaoResponseDTO {
    private String id;

    private Integer orientacoesClaras;
    private Integer comunicacaoAberta;
    private Integer informacoesEficientes;
    private Integer clarezaMetas;

    private Double media;           // média dos 4 campos acima
    private String classificacao;   // "Atenção" | "Zona de Alerta" | "Ambiente Saudável"

    private String usuarioAnonimoId;
    private Instant createdAt;
    private Instant updatedAt;
}

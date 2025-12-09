package br.com.softtek.challengersofttek.dto.cargaDeTrabalho;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class CargaDeTrabalhoResponseDTO {
    private String id;

    private Integer avaliacaoCarga;
    private Integer impactoQualidadeVida;
    private Integer horasExtras;

    private Double media;           // média dos 3 campos acima
    private String classificacao;   // "Atenção" | "Zona de Alerta" | "Ambiente Saudável"

    private String usuarioAnonimoId;
    private Instant createdAt;
    private Instant updatedAt;
}

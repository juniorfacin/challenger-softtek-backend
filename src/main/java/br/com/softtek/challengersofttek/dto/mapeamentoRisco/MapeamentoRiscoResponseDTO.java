package br.com.softtek.challengersofttek.dto.mapeamentoRisco;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MapeamentoRiscoResponseDTO {
    private String id;
    private Integer emojiDoDia;
    private Integer sentimentoHoje;
    private String usuarioAnonimoId;
    private Instant createdAt;
    private Instant updatedAt;
}

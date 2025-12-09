package br.com.softtek.challengersofttek.dto.mapeamentoRisco;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MapeamentoRiscoRequestDTO {
    @NotNull(message = "É obrigatório escolher um emoji.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 6, message = "deve ser no máximo 6.")
    private Integer emojiDoDia;

    @NotNull(message = "É obrigatório escolher um sentimento.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 6, message = "deve ser no máximo 6.")
    private Integer sentimentoHoje;
}

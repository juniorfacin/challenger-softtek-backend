package br.com.softtek.challengersofttek.dto.relacaoLideranca;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RelacaoLiderancaRequestDTO {
    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer interesseBemEstar;

    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer disponivelParaOuvir;

    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer confortoParaReportar;

    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer reconheceEntregas;

    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer confiancaTransparencia;
}

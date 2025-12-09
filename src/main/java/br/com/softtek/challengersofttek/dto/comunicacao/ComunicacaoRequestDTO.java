package br.com.softtek.challengersofttek.dto.comunicacao;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ComunicacaoRequestDTO {

    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer orientacoesClaras;

    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer comunicacaoAberta;

    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer informacoesEficientes;

    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer clarezaMetas;
}
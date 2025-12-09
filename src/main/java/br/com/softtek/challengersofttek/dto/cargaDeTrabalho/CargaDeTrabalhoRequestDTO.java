package br.com.softtek.challengersofttek.dto.cargaDeTrabalho;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CargaDeTrabalhoRequestDTO {
    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer avaliacaoCarga;

    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer impactoQualidadeVida;

    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer horasExtras;
}
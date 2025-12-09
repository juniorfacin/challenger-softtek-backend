package br.com.softtek.challengersofttek.dto.sinalDeAlerta;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SinalDeAlertaRequestDTO {
    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer sintoma;

    @NotNull(message = "é obrigatório.")
    @Min(value = 1, message = "deve ser no mínimo 1.")
    @Max(value = 5, message = "deve ser no máximo 5.")
    private Integer saudeMental;
}

package br.com.softtek.challengersofttek.dto.diagnosticoClima;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DiagnosticoClimaRequestDTO {

    @NotNull(message = "É obrigatório informar 'relacionamentoChefe' (1 a 5).")
    @Min(value = 1, message = "'relacionamentoChefe' deve ser no mínimo {value}.")
    @Max(value = 5, message = "'relacionamentoChefe' deve ser no máximo {value}.")
    private Integer relacionamentoChefe;

    @NotNull(message = "É obrigatório informar 'relacionamentoColegas' (1 a 5).")
    @Min(value = 1, message = "'relacionamentoColegas' deve ser no mínimo {value}.")
    @Max(value = 5, message = "'relacionamentoColegas' deve ser no máximo {value}.")
    private Integer relacionamentoColegas;

    @NotNull(message = "É obrigatório informar 'tratadoComRespeito' (1 a 5).")
    @Min(value = 1, message = "'tratadoComRespeito' deve ser no mínimo {value}.")
    @Max(value = 5, message = "'tratadoComRespeito' deve ser no máximo {value}.")
    private Integer tratadoComRespeito;

    @NotNull(message = "É obrigatório informar 'relacionamentoSaudavel' (1 a 5).")
    @Min(value = 1, message = "'relacionamentoSaudavel' deve ser no mínimo {value}.")
    @Max(value = 5, message = "'relacionamentoSaudavel' deve ser no máximo {value}.")
    private Integer relacionamentoSaudavel;

    @NotNull(message = "É obrigatório informar 'liberdadeExpressao' (1 a 5).")
    @Min(value = 1, message = "'liberdadeExpressao' deve ser no mínimo {value}.")
    @Max(value = 5, message = "'liberdadeExpressao' deve ser no máximo {value}.")
    private Integer liberdadeExpressao;

    @NotNull(message = "É obrigatório informar 'sentirseAcolhido' (1 a 5).")
    @Min(value = 1, message = "'sentirseAcolhido' deve ser no mínimo {value}.")
    @Max(value = 5, message = "'sentirseAcolhido' deve ser no máximo {value}.")
    private Integer sentirseAcolhido;

    @NotNull(message = "É obrigatório informar 'espiritCooperacao' (1 a 5).")
    @Min(value = 1, message = "'espiritCooperacao' deve ser no mínimo {value}.")
    @Max(value = 5, message = "'espiritCooperacao' deve ser no máximo {value}.")
    private Integer espiritCooperacao;
}

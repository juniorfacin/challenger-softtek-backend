package br.com.softtek.challengersofttek.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection = "diagnostico_clima")
public class DiagnosticoClimaModel {

    @Id
    private String id;

    private Integer relacionamentoChefe;
    private Integer relacionamentoColegas;
    private Integer tratadoComRespeito;
    private Integer relacionamentoSaudavel;
    private Integer liberdadeExpressao;
    private Integer sentirseAcolhido;
    private Integer espiritCooperacao;
    private String usuarioAnonimoId;
    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;
}

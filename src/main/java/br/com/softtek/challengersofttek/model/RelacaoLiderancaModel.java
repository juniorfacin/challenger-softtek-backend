package br.com.softtek.challengersofttek.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "relacao_lideranca")
public class RelacaoLiderancaModel {

    @Id
    private String id;

    private Integer interesseBemEstar;
    private Integer disponivelParaOuvir;   
    private Integer confortoParaReportar;   
    private Integer reconheceEntregas;      
    private Integer confiancaTransparencia; 
    private String usuarioAnonimoId;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}

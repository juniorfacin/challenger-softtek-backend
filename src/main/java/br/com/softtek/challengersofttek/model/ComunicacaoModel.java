package br.com.softtek.challengersofttek.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "comunicacao")
public class ComunicacaoModel {

    @Id
    private String id;

    private Integer orientacoesClaras;
    private Integer comunicacaoAberta;
    private Integer informacoesEficientes;
    private Integer clarezaMetas;
    private String usuarioAnonimoId;

    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;
}
package br.com.softtek.challengersofttek.dto.sinalDeAlerta;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SinalDeAlertaResponseDTO {
    private String id;
    private Integer sintoma;
    private Integer saudeMental;
    private String usuarioAnonimoId;
    private Instant createdAt;
    private Instant updatedAt;
}

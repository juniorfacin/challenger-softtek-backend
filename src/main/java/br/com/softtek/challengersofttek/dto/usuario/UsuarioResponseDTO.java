package br.com.softtek.challengersofttek.dto.usuario;

import br.com.softtek.challengersofttek.enums.RoleEnums;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponseDTO {
    private String id;
    private String nome;
    private String email;
    private RoleEnums role;
    private String token;
}

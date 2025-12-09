package br.com.softtek.challengersofttek.dto.login;

import br.com.softtek.challengersofttek.enums.RoleEnums;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {

    private String id;
    private String nome;
    private String email;
    private RoleEnums role;
    private String token;
    @Builder.Default
    private String tokenType = "Bearer";
    @Builder.Default
    private Long expiresIn = 86400L; // 24 horas em segundos
}

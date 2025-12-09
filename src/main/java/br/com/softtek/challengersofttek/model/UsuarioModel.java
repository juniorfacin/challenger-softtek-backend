package br.com.softtek.challengersofttek.model;

import br.com.softtek.challengersofttek.enums.RoleEnums;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.*;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "usuarios")
public class UsuarioModel {
    @Id
    private String id;
    private String nome;
    private String email;
    private String senha;
    private RoleEnums role;
    private String token;
}

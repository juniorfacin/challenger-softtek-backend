package br.com.softtek.challengersofttek.mapper;

import br.com.softtek.challengersofttek.model.UsuarioModel;
import br.com.softtek.challengersofttek.dto.usuario.UsuarioRequestDTO;
import br.com.softtek.challengersofttek.dto.usuario.UsuarioResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {
    public UsuarioModel toModel(UsuarioRequestDTO dto, String token, String senhaHash) {
        return UsuarioModel.builder()
                .nome(dto.getNome())
                .email(dto.getEmail())
                .senha(senhaHash)
                .role(dto.getRole())
                .token(token)
                .build();
    }

    public UsuarioResponseDTO toResponseDTO(UsuarioModel model) {
        return UsuarioResponseDTO.builder()
                .id(model.getId())
                .nome(model.getNome())
                .email(model.getEmail())
                .role(model.getRole())
                .token(model.getToken())
                .build();
    }
}

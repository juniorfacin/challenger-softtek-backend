package br.com.softtek.challengersofttek.dto.usuario;

import br.com.softtek.challengersofttek.enums.RoleEnums;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioResponseDTOTest {
    @Test
    void testGettersAndSetters() {
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        dto.setId("1");
        dto.setNome("João Silva");
        dto.setEmail("joao@teste.com");
        dto.setRole(RoleEnums.RH);
        dto.setToken("jwt-token-123");

        assertEquals("1", dto.getId());
        assertEquals("João Silva", dto.getNome());
        assertEquals("joao@teste.com", dto.getEmail());
        assertEquals(RoleEnums.RH, dto.getRole());
        assertEquals("jwt-token-123", dto.getToken());
    }

    @Test
    void testBuilder() {
        UsuarioResponseDTO dto = UsuarioResponseDTO.builder()
                .id("2")
                .nome("Maria Santos")
                .email("maria@teste.com")
                .role(RoleEnums.GESTOR)
                .token("admin-token-456")
                .build();

        assertEquals("2", dto.getId());
        assertEquals("Maria Santos", dto.getNome());
        assertEquals("maria@teste.com", dto.getEmail());
        assertEquals(RoleEnums.GESTOR, dto.getRole());
        assertEquals("admin-token-456", dto.getToken());
    }

    @Test
    void testConstrutorCompleto() {
        UsuarioResponseDTO dto = new UsuarioResponseDTO(
            "3", "Pedro Costa", "pedro@teste.com", RoleEnums.RH, "user-token-789"
        );

        assertEquals("3", dto.getId());
        assertEquals("Pedro Costa", dto.getNome());
        assertEquals("pedro@teste.com", dto.getEmail());
        assertEquals(RoleEnums.RH, dto.getRole());
        assertEquals("user-token-789", dto.getToken());
    }
}

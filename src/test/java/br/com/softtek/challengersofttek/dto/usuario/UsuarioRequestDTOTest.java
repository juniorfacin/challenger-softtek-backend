package br.com.softtek.challengersofttek.dto.usuario;

import br.com.softtek.challengersofttek.enums.RoleEnums;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioRequestDTOTest {
    @Test
    void testGettersAndSetters() {
        UsuarioRequestDTO dto = new UsuarioRequestDTO();
        dto.setNome("João Silva");
        dto.setEmail("joao@teste.com");
        dto.setSenha("123456");
        dto.setRole(RoleEnums.RH);

        assertEquals("João Silva", dto.getNome());
        assertEquals("joao@teste.com", dto.getEmail());
        assertEquals("123456", dto.getSenha());
        assertEquals(RoleEnums.RH, dto.getRole());
    }

    @Test
    void testBuilder() {
        UsuarioRequestDTO dto = UsuarioRequestDTO.builder()
                .nome("Maria Santos")
                .email("maria@teste.com")
                .senha("senha123")
                .role(RoleEnums.GESTOR)
                .build();

        assertEquals("Maria Santos", dto.getNome());
        assertEquals("maria@teste.com", dto.getEmail());
        assertEquals("senha123", dto.getSenha());
        assertEquals(RoleEnums.GESTOR, dto.getRole());
    }

    @Test
    void testValidacaoCamposObrigatorios() {
        UsuarioRequestDTO dto = new UsuarioRequestDTO();
        // Testa se os campos podem ser definidos com valores válidos
        dto.setNome("Nome Válido");
        dto.setEmail("email@valido.com");
        dto.setSenha("senha123");
        dto.setRole(RoleEnums.RH);

        assertNotNull(dto.getNome());
        assertNotNull(dto.getEmail());
        assertNotNull(dto.getSenha());
        assertNotNull(dto.getRole());
    }
}

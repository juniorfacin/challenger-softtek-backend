package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.usuario.UsuarioRequestDTO;
import br.com.softtek.challengersofttek.dto.usuario.UsuarioResponseDTO;
import br.com.softtek.challengersofttek.enums.RoleEnums;
import br.com.softtek.challengersofttek.service.UsuarioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UsuarioControllerTest {

    private MockMvc mockMvc;
    @Mock
    private UsuarioService usuarioService;
    @InjectMocks
    private UsuarioController controller;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private UsuarioRequestDTO requestDTO;
    private UsuarioResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        requestDTO = UsuarioRequestDTO.builder()
                .nome("João Silva")
                .email("joao@teste.com")
                .senha("123456")
                .role(RoleEnums.RH)
                .build();

        responseDTO = UsuarioResponseDTO.builder()
                .id("1")
                .nome("João Silva")
                .email("joao@teste.com")
                .role(RoleEnums.RH)
                .token("jwt-token")
                .build();
    }

    @Test
    void testRegistrar() throws Exception {
        when(usuarioService.criarUsuario(any(UsuarioRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/usuarios/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value("1"))
                .andExpect(jsonPath("$.data.nome").value("João Silva"))
                .andExpect(jsonPath("$.data.email").value("joao@teste.com"))
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Usuário criado com sucesso"));
    }

    @Test
    void testRegistrarEmailExistente() throws Exception {
        when(usuarioService.criarUsuario(any(UsuarioRequestDTO.class)))
                .thenThrow(new RuntimeException("Email já existe"));

        mockMvc.perform(post("/api/v1/usuarios/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Email já existe"));
    }

    @Test
    void testBuscarPorId() throws Exception {
        String id = "1";
        when(usuarioService.buscarUsuarioPorId(id)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/v1/usuarios/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("1"))
                .andExpect(jsonPath("$.data.nome").value("João Silva"))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Usuário encontrado"));
    }

    @Test
    void testBuscarPorIdNaoEncontrado() throws Exception {
        String id = "999";
        when(usuarioService.buscarUsuarioPorId(id))
                .thenThrow(new RuntimeException("Usuário não encontrado"));

        mockMvc.perform(get("/api/v1/usuarios/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Usuário não encontrado"));
    }

    @Test
    void testAtualizar() throws Exception {
        String id = "1";
        when(usuarioService.atualizarUsuario(eq(id), any(UsuarioRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(put("/api/v1/usuarios/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("1"))
                .andExpect(jsonPath("$.data.nome").value("João Silva"))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Usuário atualizado com sucesso"));
    }

    @Test
    void testAtualizarUsuarioNaoEncontrado() throws Exception {
        String id = "999";
        when(usuarioService.atualizarUsuario(eq(id), any(UsuarioRequestDTO.class)))
                .thenThrow(new RuntimeException("Usuário não encontrado"));

        mockMvc.perform(put("/api/v1/usuarios/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Usuário não encontrado"));
    }

    @Test
    void testDeletar() throws Exception {
        String id = "1";

        mockMvc.perform(delete("/api/v1/usuarios/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.status").value(204))
                .andExpect(jsonPath("$.message").value("Usuário deletado com sucesso"));
    }

    @Test
    void testDeletarUsuarioNaoEncontrado() throws Exception {
        String id = "999";
        doThrow(new RuntimeException("Usuário não encontrado"))
                .when(usuarioService).deletarUsuario(id);

        mockMvc.perform(delete("/api/v1/usuarios/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Usuário não encontrado"));
    }
}

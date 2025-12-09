package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.dto.usuario.UsuarioRequestDTO;
import br.com.softtek.challengersofttek.dto.usuario.UsuarioResponseDTO;
import br.com.softtek.challengersofttek.enums.RoleEnums;
import br.com.softtek.challengersofttek.mapper.UsuarioMapper;
import br.com.softtek.challengersofttek.model.UsuarioModel;
import br.com.softtek.challengersofttek.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private UsuarioMapper usuarioMapper;
    @Mock
    private AuditLogService auditLogService;
    @InjectMocks
    private UsuarioService service;

    private UsuarioRequestDTO requestDTO;
    private UsuarioModel usuarioModel;
    private UsuarioResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        requestDTO = UsuarioRequestDTO.builder()
                .nome("João Silva")
                .email("joao@teste.com")
                .senha("123456")
                .role(RoleEnums.RH)
                .build();

        usuarioModel = UsuarioModel.builder()
                .id("1")
                .nome("João Silva")
                .email("joao@teste.com")
                .senha("hashedPassword")
                .role(RoleEnums.RH)
                .build();

        responseDTO = UsuarioResponseDTO.builder()
                .id("1")
                .nome("João Silva")
                .email("joao@teste.com")
                .role(RoleEnums.RH)
                .build();
    }

    @Test
    void testCriarUsuario() {
        when(usuarioRepository.existsByEmail("joao@teste.com")).thenReturn(false);
        when(usuarioMapper.toModel(eq(requestDTO), isNull(), anyString())).thenReturn(usuarioModel);
        when(usuarioRepository.save(usuarioModel)).thenReturn(usuarioModel);
        when(usuarioMapper.toResponseDTO(usuarioModel)).thenReturn(responseDTO);

        UsuarioResponseDTO result = service.criarUsuario(requestDTO);

        assertNotNull(result);
        assertEquals("João Silva", result.getNome());
        assertEquals("joao@teste.com", result.getEmail());
        verify(usuarioRepository).save(usuarioModel);
        verify(auditLogService).logSave(anyString(), eq("CREATE"), eq("Usuario"), anyString(), isNull(), any());
    }

    @Test
    void testCriarUsuarioEmailExistente() {
        when(usuarioRepository.existsByEmail("joao@teste.com")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> service.criarUsuario(requestDTO));

        assertEquals("Email já existe", exception.getMessage());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void testAutenticar() {
        // Hash SHA-256 correto para "123456" usando algoritmo do UsuarioService
        String senhaHash = "jZae727K08KaOmKSgOaGzww/XVqGr/PKEgIMkjrcbJI=";
        UsuarioModel usuarioComSenhaHash = usuarioModel.toBuilder().senha(senhaHash).build();

        when(usuarioRepository.findByEmail("joao@teste.com")).thenReturn(Optional.of(usuarioComSenhaHash));
        when(usuarioMapper.toResponseDTO(any(UsuarioModel.class))).thenReturn(responseDTO);

        UsuarioResponseDTO result = service.autenticar("joao@teste.com", "123456");

        assertNotNull(result);
        assertEquals("João Silva", result.getNome());
        verify(usuarioRepository).findByEmail("joao@teste.com");
    }

    @Test
    void testAutenticarEmailNaoEncontrado() {
        when(usuarioRepository.findByEmail("joao@teste.com")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> service.autenticar("joao@teste.com", "123456"));

        assertEquals("Credenciais inválidas", exception.getMessage());
    }

    @Test
    void testAutenticarSenhaInvalida() {
        String senhaHash = "hashDiferente";
        UsuarioModel usuarioComSenhaHash = usuarioModel.toBuilder().senha(senhaHash).build();

        when(usuarioRepository.findByEmail("joao@teste.com")).thenReturn(Optional.of(usuarioComSenhaHash));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> service.autenticar("joao@teste.com", "senhaErrada"));

        assertEquals("Credenciais inválidas", exception.getMessage());
    }

    @Test
    void testDeletarUsuario() {
        when(usuarioRepository.findById("1")).thenReturn(Optional.of(usuarioModel));

        service.deletarUsuario("1");

        verify(usuarioRepository).delete(usuarioModel);
        verify(auditLogService).logSave(eq("joao@teste.com"), eq("DELETE"), eq("Usuario"), eq("1"), eq(usuarioModel), isNull());
    }

    @Test
    void testDeletarUsuarioNaoEncontrado() {
        when(usuarioRepository.findById("1")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> service.deletarUsuario("1"));

        assertEquals("Usuário não encontrado", exception.getMessage());
        verify(usuarioRepository, never()).delete(any());
    }

    @Test
    void testValidarTokenInvalido() {
        boolean result = service.validarToken("tokenInvalido");

        assertFalse(result);
    }

    @Test
    void testObterEmailDoTokenInvalido() {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> service.obterEmailDoToken("tokenInvalido"));

        assertEquals("Token inválido", exception.getMessage());
    }
}

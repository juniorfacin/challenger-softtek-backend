package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.config.AnonContext;
import br.com.softtek.challengersofttek.dto.metrics.MetricsMensaisDTO;
import br.com.softtek.challengersofttek.model.DiagnosticoClimaModel;
import br.com.softtek.challengersofttek.repository.DiagnosticoClimaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DiagnosticoClimaServiceTest {

    @Mock
    private DiagnosticoClimaRepository repository;

    @Mock
    private AnonContext anon;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private DiagnosticoClimaService service;

    private DiagnosticoClimaModel model;
    private final String ANON_USER_ID = "user123";
    private final ZoneId zone = ZoneId.systemDefault();

    @BeforeEach
    void setUp() {
        model = new DiagnosticoClimaModel();
        model.setId("test-id");
        model.setRelacionamentoChefe(4);
        model.setRelacionamentoColegas(5);
        model.setTratadoComRespeito(4);
        model.setRelacionamentoSaudavel(5);
        model.setLiberdadeExpressao(3);
        model.setSentirseAcolhido(4);
        model.setEspiritCooperacao(5);
        model.setUsuarioAnonimoId(ANON_USER_ID);
        model.setCreatedAt(Instant.now());
        model.setUpdatedAt(Instant.now());
    }

    @Test
    void testSalvar_ComUsuarioValido() {
        // Arrange
        when(anon.currentAnonUserId()).thenReturn(ANON_USER_ID);
        when(repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(eq(ANON_USER_ID), any(), any()))
                .thenReturn(Optional.empty());
        when(repository.save(any())).thenReturn(model);

        DiagnosticoClimaModel novoModel = new DiagnosticoClimaModel();
        novoModel.setRelacionamentoChefe(4);
        novoModel.setRelacionamentoColegas(5);
        novoModel.setTratadoComRespeito(4);
        novoModel.setRelacionamentoSaudavel(5);
        novoModel.setLiberdadeExpressao(3);
        novoModel.setSentirseAcolhido(4);
        novoModel.setEspiritCooperacao(5);

        // Act
        DiagnosticoClimaModel resultado = service.salvar(novoModel);

        // Assert
        assertNotNull(resultado);
        assertEquals(ANON_USER_ID, resultado.getUsuarioAnonimoId());
        verify(repository).save(any());
        verify(auditLogService).logSave(eq(ANON_USER_ID), eq("CREATE"), eq("DiagnosticoClima"),
                                       eq(null), eq(null), any());
    }

    @Test
    void testSalvar_SemUsuarioAnonimo() {
        // Arrange
        when(anon.currentAnonUserId()).thenReturn(null);

        DiagnosticoClimaModel novoModel = new DiagnosticoClimaModel();
        novoModel.setRelacionamentoChefe(4);

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> service.salvar(novoModel));

        assertEquals("X-Anon-Token obrigatório", exception.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void testSalvar_JaExisteDiagnosticoHoje() {
        // Arrange
        when(anon.currentAnonUserId()).thenReturn(ANON_USER_ID);
        when(repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(eq(ANON_USER_ID), any(), any()))
                .thenReturn(Optional.of(model));

        DiagnosticoClimaModel novoModel = new DiagnosticoClimaModel();
        novoModel.setRelacionamentoChefe(4);

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> service.salvar(novoModel));

        assertEquals("Já existe um diagnóstico para hoje", exception.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void testBuscarPorId_Encontrado() {
        // Arrange
        when(repository.findById("test-id")).thenReturn(Optional.of(model));

        // Act
        Optional<DiagnosticoClimaModel> resultado = service.buscarPorId("test-id");

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("test-id", resultado.get().getId());
        verify(repository).findById("test-id");
    }

    @Test
    void testBuscarPorId_NaoEncontrado() {
        // Arrange
        when(repository.findById("inexistente")).thenReturn(Optional.empty());

        // Act
        Optional<DiagnosticoClimaModel> resultado = service.buscarPorId("inexistente");

        // Assert
        assertFalse(resultado.isPresent());
        verify(repository).findById("inexistente");
    }

    @Test
    void testListar() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<DiagnosticoClimaModel> page = new PageImpl<>(Arrays.asList(model));
        when(repository.findAll(pageable)).thenReturn(page);

        // Act
        Page<DiagnosticoClimaModel> resultado = service.listar(pageable);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getContent().size());
        assertEquals(model.getId(), resultado.getContent().get(0).getId());
        verify(repository).findAll(pageable);
    }

    @Test
    void testListarPorUsuario() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<DiagnosticoClimaModel> page = new PageImpl<>(Arrays.asList(model));
        when(repository.findAllByUsuarioAnonimoId(ANON_USER_ID, pageable)).thenReturn(page);

        // Act
        Page<DiagnosticoClimaModel> resultado = service.listarPorUsuario(ANON_USER_ID, pageable);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getContent().size());
        assertEquals(ANON_USER_ID, resultado.getContent().get(0).getUsuarioAnonimoId());
        verify(repository).findAllByUsuarioAnonimoId(ANON_USER_ID, pageable);
    }

    @Test
    void testDeletar() {
        // Arrange
        when(repository.findById("test-id")).thenReturn(Optional.of(model));
        when(anon.currentAnonUserId()).thenReturn(ANON_USER_ID);

        // Act
        service.deletar("test-id");

        // Assert
        verify(repository).deleteById("test-id");
        verify(auditLogService).logSave(eq(ANON_USER_ID), eq("DELETE"), eq("DiagnosticoClima"),
                                       eq("test-id"), eq(model), eq(null));
    }

    @Test
    void testAtualizar_ComSucesso() {
        // Arrange
        DiagnosticoClimaModel modelExistente = new DiagnosticoClimaModel();
        modelExistente.setId("test-id");
        modelExistente.setRelacionamentoChefe(3);
        modelExistente.setRelacionamentoColegas(3);
        modelExistente.setTratadoComRespeito(3);
        modelExistente.setRelacionamentoSaudavel(3);
        modelExistente.setLiberdadeExpressao(3);
        modelExistente.setSentirseAcolhido(3);
        modelExistente.setEspiritCooperacao(3);
        modelExistente.setUsuarioAnonimoId(ANON_USER_ID);

        DiagnosticoClimaModel modelAtualizado = new DiagnosticoClimaModel();
        modelAtualizado.setRelacionamentoChefe(5);
        modelAtualizado.setRelacionamentoColegas(5);
        modelAtualizado.setTratadoComRespeito(5);
        modelAtualizado.setRelacionamentoSaudavel(5);
        modelAtualizado.setLiberdadeExpressao(5);
        modelAtualizado.setSentirseAcolhido(5);
        modelAtualizado.setEspiritCooperacao(5);

        when(repository.findById("test-id")).thenReturn(Optional.of(modelExistente));
        when(repository.save(any())).thenReturn(modelExistente);
        when(anon.currentAnonUserId()).thenReturn(ANON_USER_ID);

        // Act
        DiagnosticoClimaModel resultado = service.atualizar("test-id", modelAtualizado);

        // Assert
        assertNotNull(resultado);
        assertEquals(5, resultado.getRelacionamentoChefe());
        assertEquals(5, resultado.getRelacionamentoColegas());
        verify(repository).save(any());
        verify(auditLogService).logSave(eq(ANON_USER_ID), eq("UPDATE"), eq("DiagnosticoClima"),
                                       eq("test-id"), any(), any());
    }

    @Test
    void testAtualizar_NaoEncontrado() {
        // Arrange
        when(repository.findById("inexistente")).thenReturn(Optional.empty());

        DiagnosticoClimaModel modelAtualizado = new DiagnosticoClimaModel();
        modelAtualizado.setRelacionamentoChefe(5);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> service.atualizar("inexistente", modelAtualizado));

        assertEquals("Diagnóstico de clima não encontrado com id: inexistente", exception.getMessage());
        verify(repository, never()).save(any());
    }
}

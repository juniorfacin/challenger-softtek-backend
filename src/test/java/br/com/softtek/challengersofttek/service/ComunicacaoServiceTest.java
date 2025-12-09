package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.config.AnonContext;
import br.com.softtek.challengersofttek.dto.metrics.MetricsMensaisDTO;
import br.com.softtek.challengersofttek.model.ComunicacaoModel;
import br.com.softtek.challengersofttek.repository.ComunicacaoRepository;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComunicacaoServiceTest {

    @Mock
    private ComunicacaoRepository repository;

    @Mock
    private AnonContext anon;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private ComunicacaoService service;

    private ComunicacaoModel model;
    private final String ANON_USER_ID = "user123";

    @BeforeEach
    void setUp() {
        model = new ComunicacaoModel();
        model.setId("test-id");
        model.setOrientacoesClaras(4);
        model.setComunicacaoAberta(3);
        model.setInformacoesEficientes(5);
        model.setClarezaMetas(4);
        model.setUsuarioAnonimoId(ANON_USER_ID);
        model.setCreatedAt(Instant.now());
        model.setUpdatedAt(Instant.now());
    }

    @Test
    void testSalvar_ComUsuarioAnonimo_DeveSalvarComSucesso() {
        // Arrange
        ComunicacaoModel novoModel = new ComunicacaoModel();
        novoModel.setOrientacoesClaras(4);
        novoModel.setComunicacaoAberta(3);
        novoModel.setInformacoesEficientes(5);
        novoModel.setClarezaMetas(4);

        when(anon.currentAnonUserId()).thenReturn(ANON_USER_ID);
        when(repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
                eq(ANON_USER_ID), any(Instant.class), any(Instant.class)))
                .thenReturn(Optional.empty());
        when(repository.save(any(ComunicacaoModel.class))).thenReturn(model);

        // Act
        ComunicacaoModel resultado = service.salvar(novoModel);

        // Assert
        assertNotNull(resultado);
        assertEquals(ANON_USER_ID, resultado.getUsuarioAnonimoId());
        verify(repository, times(1)).save(any(ComunicacaoModel.class));
        verify(auditLogService, times(1)).logSave(
                eq(ANON_USER_ID), eq("CREATE"), eq("Comunicacao"),
                any(), eq(null), any(ComunicacaoModel.class));
    }

    @Test
    void testSalvar_SemTokenAnonimo_DeveLancarExcecao() {
        // Arrange
        ComunicacaoModel novoModel = new ComunicacaoModel();
        novoModel.setOrientacoesClaras(4);
        novoModel.setComunicacaoAberta(3);
        novoModel.setInformacoesEficientes(5);
        novoModel.setClarezaMetas(4);

        when(anon.currentAnonUserId()).thenReturn(null);

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> service.salvar(novoModel));
        assertEquals("X-Anon-Token obrigatório", exception.getMessage());
        verify(repository, never()).save(any(ComunicacaoModel.class));
    }

    @Test
    void testSalvar_ComAvaliacaoJaExistenteHoje_DeveLancarExcecao() {
        // Arrange
        ComunicacaoModel novoModel = new ComunicacaoModel();
        novoModel.setOrientacoesClaras(4);
        novoModel.setComunicacaoAberta(3);
        novoModel.setInformacoesEficientes(5);
        novoModel.setClarezaMetas(4);
        novoModel.setUsuarioAnonimoId(ANON_USER_ID);

        when(anon.currentAnonUserId()).thenReturn(ANON_USER_ID);
        when(repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(
                eq(ANON_USER_ID), any(Instant.class), any(Instant.class)))
                .thenReturn(Optional.of(model));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> service.salvar(novoModel));
        assertEquals("Já existe uma avaliação de comunicação para hoje", exception.getMessage());
        verify(repository, never()).save(any(ComunicacaoModel.class));
    }

    @Test
    void testBuscarPorId_ComIdExistente_DeveRetornarModel() {
        // Arrange
        when(repository.findById("test-id")).thenReturn(Optional.of(model));

        // Act
        Optional<ComunicacaoModel> resultado = service.buscarPorId("test-id");

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("test-id", resultado.get().getId());
        verify(repository, times(1)).findById("test-id");
    }

    @Test
    void testBuscarPorId_ComIdInexistente_DeveRetornarEmpty() {
        // Arrange
        when(repository.findById("invalid-id")).thenReturn(Optional.empty());

        // Act
        Optional<ComunicacaoModel> resultado = service.buscarPorId("invalid-id");

        // Assert
        assertFalse(resultado.isPresent());
        verify(repository, times(1)).findById("invalid-id");
    }

    @Test
    void testListar_DeveRetornarPaginaDeModels() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<ComunicacaoModel> models = Arrays.asList(model);
        Page<ComunicacaoModel> page = new PageImpl<>(models, pageable, 1);

        when(repository.findAll(pageable)).thenReturn(page);

        // Act
        Page<ComunicacaoModel> resultado = service.listar(pageable);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        assertEquals("test-id", resultado.getContent().get(0).getId());
        verify(repository, times(1)).findAll(pageable);
    }

    @Test
    void testListarPorUsuario_DeveRetornarPaginaDeModelsDoUsuario() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<ComunicacaoModel> models = Arrays.asList(model);
        Page<ComunicacaoModel> page = new PageImpl<>(models, pageable, 1);

        when(repository.findAllByUsuarioAnonimoId(ANON_USER_ID, pageable)).thenReturn(page);

        // Act
        Page<ComunicacaoModel> resultado = service.listarPorUsuario(ANON_USER_ID, pageable);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        assertEquals(ANON_USER_ID, resultado.getContent().get(0).getUsuarioAnonimoId());
        verify(repository, times(1)).findAllByUsuarioAnonimoId(ANON_USER_ID, pageable);
    }

    @Test
    void testDeletar_ComIdExistente_DeveDeletarComSucesso() {
        // Arrange
        when(repository.findById("test-id")).thenReturn(Optional.of(model));
        doNothing().when(repository).deleteById("test-id");

        // Act
        service.deletar("test-id");

        // Assert
        verify(repository, times(1)).findById("test-id");
        verify(repository, times(1)).deleteById("test-id");
        verify(auditLogService, times(1)).logSave(
                eq(ANON_USER_ID), eq("DELETE"), eq("Comunicacao"),
                eq("test-id"), eq(model), eq(null));
    }

    @Test
    void testDeletar_ComIdInexistente_DeveLancarExcecao() {
        // Arrange
        when(repository.findById("invalid-id")).thenReturn(Optional.empty());

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> service.deletar("invalid-id"));
        assertEquals("Avaliação de comunicação não encontrada", exception.getMessage());
        verify(repository, times(1)).findById("invalid-id");
        verify(repository, never()).deleteById(anyString());
    }

    @Test
    void testAtualizar_ComIdExistente_DeveAtualizarComSucesso() {
        // Arrange
        ComunicacaoModel modelAtualizado = new ComunicacaoModel();
        modelAtualizado.setOrientacoesClaras(5);
        modelAtualizado.setComunicacaoAberta(4);
        modelAtualizado.setInformacoesEficientes(3);
        modelAtualizado.setClarezaMetas(5);

        ComunicacaoModel modelSalvo = new ComunicacaoModel();
        modelSalvo.setId("test-id");
        modelSalvo.setOrientacoesClaras(5);
        modelSalvo.setComunicacaoAberta(4);
        modelSalvo.setInformacoesEficientes(3);
        modelSalvo.setClarezaMetas(5);
        modelSalvo.setUsuarioAnonimoId(ANON_USER_ID);

        when(repository.findById("test-id")).thenReturn(Optional.of(model));
        when(repository.save(any(ComunicacaoModel.class))).thenReturn(modelSalvo);
        when(anon.currentAnonUserId()).thenReturn(ANON_USER_ID);

        // Act
        ComunicacaoModel resultado = service.atualizar("test-id", modelAtualizado);

        // Assert
        assertNotNull(resultado);
        assertEquals("test-id", resultado.getId());
        assertEquals(5, resultado.getOrientacoesClaras());
        assertEquals(4, resultado.getComunicacaoAberta());
        verify(repository, times(1)).findById("test-id");
        verify(repository, times(1)).save(any(ComunicacaoModel.class));
        verify(auditLogService, times(1)).logSave(
                eq(ANON_USER_ID), eq("UPDATE"), eq("Comunicacao"),
                eq("test-id"), any(ComunicacaoModel.class), eq(modelSalvo));
    }

    @Test
    void testAtualizar_ComIdInexistente_DeveLancarExcecao() {
        // Arrange
        ComunicacaoModel modelAtualizado = new ComunicacaoModel();
        modelAtualizado.setOrientacoesClaras(5);
        modelAtualizado.setComunicacaoAberta(4);
        modelAtualizado.setInformacoesEficientes(3);
        modelAtualizado.setClarezaMetas(5);

        when(repository.findById("invalid-id")).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.atualizar("invalid-id", modelAtualizado));
        assertEquals("Avaliação de comunicação não encontrada com id: invalid-id", exception.getMessage());
        verify(repository, times(1)).findById("invalid-id");
        verify(repository, never()).save(any(ComunicacaoModel.class));
    }
}

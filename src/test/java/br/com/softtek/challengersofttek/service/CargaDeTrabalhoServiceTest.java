package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.config.AnonContext;
import br.com.softtek.challengersofttek.dto.metrics.CargaTrabalhoMensaisDTO;
import br.com.softtek.challengersofttek.model.CargaDeTrabalhoModel;
import br.com.softtek.challengersofttek.repository.CargaDeTrabalhoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CargaDeTrabalhoServiceTest {
    @Mock
    private CargaDeTrabalhoRepository repository;
    @Mock
    private AnonContext anon;
    @Mock
    private AuditLogService auditLogService;
    @InjectMocks
    private CargaDeTrabalhoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSalvarNovoRegistro() {
        CargaDeTrabalhoModel registro = new CargaDeTrabalhoModel();
        registro.setUsuarioAnonimoId(null);
        when(anon.currentAnonUserId()).thenReturn("anonId");
        when(repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(anyString(), any(), any())).thenReturn(Optional.empty());
        when(repository.save(any(CargaDeTrabalhoModel.class))).thenAnswer(i -> i.getArgument(0));

        CargaDeTrabalhoModel salvo = service.salvar(registro);
        assertEquals("anonId", salvo.getUsuarioAnonimoId());
        verify(auditLogService).logSave(eq("anonId"), eq("CREATE"), eq("CargaDeTrabalho"), isNull(), isNull(), eq(salvo));
        verify(repository).save(salvo);
    }

    @Test
    void testSalvarDuplicadoNoMesmoDia() {
        CargaDeTrabalhoModel registro = new CargaDeTrabalhoModel();
        registro.setUsuarioAnonimoId("anonId");
        when(repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(anyString(), any(), any())).thenReturn(Optional.of(new CargaDeTrabalhoModel()));
        assertThrows(IllegalStateException.class, () -> service.salvar(registro));
    }

    @Test
    void testSalvarSemAnonId() {
        CargaDeTrabalhoModel registro = new CargaDeTrabalhoModel();
        registro.setUsuarioAnonimoId(null);
        when(anon.currentAnonUserId()).thenReturn(null);
        assertThrows(IllegalStateException.class, () -> service.salvar(registro));
    }

    @Test
    void testListar() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<CargaDeTrabalhoModel> page = new PageImpl<>(List.of(new CargaDeTrabalhoModel()));
        when(repository.findAll(pageable)).thenReturn(page);
        assertEquals(1, service.listar(pageable).getTotalElements());
    }

    @Test
    void testListarPorUsuario() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<CargaDeTrabalhoModel> page = new PageImpl<>(List.of(new CargaDeTrabalhoModel()));
        when(repository.findAllByUsuarioAnonimoId(eq("anonId"), eq(pageable))).thenReturn(page);
        assertEquals(1, service.listarPorUsuario("anonId", pageable).getTotalElements());
    }

    @Test
    void testBuscarPorId() {
        CargaDeTrabalhoModel model = new CargaDeTrabalhoModel();
        when(repository.findById("id")).thenReturn(Optional.of(model));
        assertTrue(service.buscarPorId("id").isPresent());
    }

    @Test
    void testAtualizarSucesso() {
        CargaDeTrabalhoModel existente = new CargaDeTrabalhoModel();
        existente.setId("id");
        existente.setAvaliacaoCarga(1);
        existente.setImpactoQualidadeVida(2);
        existente.setHorasExtras(3);
        existente.setUsuarioAnonimoId("anonId");
        existente.setCreatedAt(Instant.now());
        existente.setUpdatedAt(Instant.now());
        CargaDeTrabalhoModel atualizado = new CargaDeTrabalhoModel();
        atualizado.setAvaliacaoCarga(5);
        atualizado.setImpactoQualidadeVida(4);
        atualizado.setHorasExtras(2);
        when(repository.findById("id")).thenReturn(Optional.of(existente));
        when(repository.save(any(CargaDeTrabalhoModel.class))).thenAnswer(i -> i.getArgument(0));
        when(anon.currentAnonUserId()).thenReturn("anonId");
        CargaDeTrabalhoModel salvo = service.atualizar("id", atualizado);
        assertEquals(5, salvo.getAvaliacaoCarga());
        verify(auditLogService).logSave(eq("anonId"), eq("UPDATE"), eq("CargaDeTrabalho"), eq("id"), any(), eq(salvo));
    }

    @Test
    void testAtualizarNaoEncontrado() {
        when(repository.findById("id")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.atualizar("id", new CargaDeTrabalhoModel()));
    }

    @Test
    void testDeletar() {
        CargaDeTrabalhoModel old = new CargaDeTrabalhoModel();
        when(repository.findById("id")).thenReturn(Optional.of(old));
        doNothing().when(repository).deleteById("id");
        when(anon.currentAnonUserId()).thenReturn("anonId");
        service.deletar("id");
        verify(auditLogService).logSave(eq("anonId"), eq("DELETE"), eq("CargaDeTrabalho"), eq("id"), eq(old), isNull());
        verify(repository).deleteById("id");
    }
}

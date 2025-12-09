package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.config.AnonContext;
import br.com.softtek.challengersofttek.model.SinalDeAlertaModel;
import br.com.softtek.challengersofttek.repository.SinalDeAlertaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SinalDeAlertaServiceTest {
    @Mock
    private SinalDeAlertaRepository repository;
    @Mock
    private AnonContext anon;
    @Mock
    private AuditLogService auditLogService;
    @InjectMocks
    private SinalDeAlertaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSalvar() {
        SinalDeAlertaModel registro = new SinalDeAlertaModel();
        registro.setUsuarioAnonimoId("anon1");
        registro.setSintoma(3);
        registro.setSaudeMental(4);
        when(repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(anyString(), any(), any())).thenReturn(Optional.empty());
        when(repository.save(registro)).thenReturn(registro);
        SinalDeAlertaModel salvo = service.salvar(registro);
        assertNotNull(salvo);
        verify(repository).save(registro);
        verify(auditLogService).logSave(anyString(), eq("CREATE"), eq("SinalDeAlerta"), isNull(), isNull(), eq(registro));
    }

    @Test
    void testBuscarPorId() {
        String id = "abc";
        SinalDeAlertaModel model = new SinalDeAlertaModel();
        when(repository.findById(id)).thenReturn(Optional.of(model));
        Optional<SinalDeAlertaModel> result = service.buscarPorId(id);
        assertTrue(result.isPresent());
        verify(repository).findById(id);
    }

    @Test
    void testListar() {
        Pageable pageable = PageRequest.of(0, 10);
        List<SinalDeAlertaModel> models = Arrays.asList(new SinalDeAlertaModel(), new SinalDeAlertaModel());
        Page<SinalDeAlertaModel> page = new PageImpl<>(models);
        when(repository.findAll(pageable)).thenReturn(page);
        Page<SinalDeAlertaModel> result = service.listar(pageable);
        assertEquals(2, result.getContent().size());
        verify(repository).findAll(pageable);
    }

    @Test
    void testListarPorUsuario() {
        String usuarioId = "anon1";
        Pageable pageable = PageRequest.of(0, 10);
        List<SinalDeAlertaModel> models = Arrays.asList(new SinalDeAlertaModel());
        Page<SinalDeAlertaModel> page = new PageImpl<>(models);
        when(repository.findAllByUsuarioAnonimoId(usuarioId, pageable)).thenReturn(page);
        Page<SinalDeAlertaModel> result = service.listarPorUsuario(usuarioId, pageable);
        assertEquals(1, result.getContent().size());
        verify(repository).findAllByUsuarioAnonimoId(usuarioId, pageable);
    }

    @Test
    void testAtualizar() {
        String id = "abc";
        SinalDeAlertaModel existente = new SinalDeAlertaModel();
        existente.setId(id);
        existente.setSintoma(1);
        existente.setSaudeMental(2);
        existente.setUsuarioAnonimoId("anon1");
        existente.setCreatedAt(Instant.now());
        existente.setUpdatedAt(Instant.now());
        SinalDeAlertaModel atualizado = new SinalDeAlertaModel();
        atualizado.setSintoma(4);
        atualizado.setSaudeMental(5);
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(repository.save(any(SinalDeAlertaModel.class))).thenReturn(existente);
        when(anon.currentAnonUserId()).thenReturn("anon1");
        SinalDeAlertaModel result = service.atualizar(id, atualizado);
        assertNotNull(result);
        verify(repository).save(any(SinalDeAlertaModel.class));
        verify(auditLogService).logSave(anyString(), eq("UPDATE"), eq("SinalDeAlerta"), eq(id), any(), any());
    }

    @Test
    void testDeletar() {
        String id = "abc";
        SinalDeAlertaModel model = new SinalDeAlertaModel();
        model.setUsuarioAnonimoId("anon1");
        when(repository.findById(id)).thenReturn(Optional.of(model));
        service.deletar(id);
        verify(repository).delete(model);
        verify(auditLogService).logSave(eq("anon1"), eq("DELETE"), eq("SinalDeAlerta"), eq(id), eq(model), isNull());
    }
}

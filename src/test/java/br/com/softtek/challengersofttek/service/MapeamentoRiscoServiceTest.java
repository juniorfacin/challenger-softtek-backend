package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.config.AnonContext;
import br.com.softtek.challengersofttek.model.MapeamentoRiscoModel;
import br.com.softtek.challengersofttek.repository.MapeamentoRiscoRepository;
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

class MapeamentoRiscoServiceTest {
    @Mock
    private MapeamentoRiscoRepository repository;
    @Mock
    private AnonContext anon;
    @Mock
    private AuditLogService auditLogService;
    @InjectMocks
    private MapeamentoRiscoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSalvar() {
        MapeamentoRiscoModel registro = new MapeamentoRiscoModel();
        registro.setUsuarioAnonimoId("anon1");
        when(repository.findFirstByUsuarioAnonimoIdAndCreatedAtBetween(anyString(), any(), any())).thenReturn(Optional.empty());
        when(repository.save(registro)).thenReturn(registro);
        MapeamentoRiscoModel salvo = service.salvar(registro);
        assertNotNull(salvo);
        verify(repository).save(registro);
    }

    @Test
    void testBuscarPorId() {
        String id = "abc";
        MapeamentoRiscoModel model = new MapeamentoRiscoModel();
        when(repository.findById(id)).thenReturn(Optional.of(model));
        Optional<MapeamentoRiscoModel> result = service.buscarPorId(id);
        assertTrue(result.isPresent());
        verify(repository).findById(id);
    }

    @Test
    void testListar() {
        Pageable pageable = PageRequest.of(0, 10);
        List<MapeamentoRiscoModel> models = Arrays.asList(new MapeamentoRiscoModel(), new MapeamentoRiscoModel());
        Page<MapeamentoRiscoModel> page = new PageImpl<>(models);
        when(repository.findAll(pageable)).thenReturn(page);
        Page<MapeamentoRiscoModel> result = service.listar(pageable);
        assertEquals(2, result.getContent().size());
        verify(repository).findAll(pageable);
    }

    @Test
    void testAtualizar() {
        String id = "abc";
        MapeamentoRiscoModel existente = new MapeamentoRiscoModel();
        existente.setId(id);
        existente.setEmojiDoDia(1);
        existente.setSentimentoHoje(2);
        existente.setUsuarioAnonimoId("anon1");
        existente.setCreatedAt(Instant.now());
        existente.setUpdatedAt(Instant.now());
        MapeamentoRiscoModel atualizado = new MapeamentoRiscoModel();
        atualizado.setEmojiDoDia(3);
        atualizado.setSentimentoHoje(4);
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(repository.save(any(MapeamentoRiscoModel.class))).thenReturn(existente);
        MapeamentoRiscoModel result = service.atualizar(id, atualizado);
        assertNotNull(result);
        verify(repository).save(any(MapeamentoRiscoModel.class));
    }
}

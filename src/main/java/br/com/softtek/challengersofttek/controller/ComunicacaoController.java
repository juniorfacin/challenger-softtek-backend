package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.comunicacao.ComunicacaoRequestDTO;
import br.com.softtek.challengersofttek.dto.comunicacao.ComunicacaoResponseDTO;
import br.com.softtek.challengersofttek.dto.metrics.MetricsMensaisDTO;
import br.com.softtek.challengersofttek.exception.ResourceNotFoundException;
import br.com.softtek.challengersofttek.mapper.ComunicacaoMapper;
import br.com.softtek.challengersofttek.model.ApiResponseModel;
import br.com.softtek.challengersofttek.model.ComunicacaoModel;
import br.com.softtek.challengersofttek.model.PageResponse;
import br.com.softtek.challengersofttek.service.ComunicacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/comunicacao")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Avaliações de Comunicação", description = "Gerenciamento de avaliações de comunicação")
public class ComunicacaoController {

    private final ComunicacaoService service;

    @PostMapping
    @Operation(summary = "Criar avaliação de comunicação", description = "Cria uma nova avaliação de comunicação com 4 critérios.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Avaliação criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<ComunicacaoResponseDTO>> salvar(@Valid @RequestBody ComunicacaoRequestDTO dto) {
        log.info("Iniciando salvar(ComunicacaoRequestDTO) com dto: {}", dto);
        log.info("Criando avaliação de comunicação: {}", dto);

        ComunicacaoModel nova = ComunicacaoMapper.toModel(dto);
        ComunicacaoModel salva = service.salvar(nova);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 201, "Avaliação criada com sucesso",
                        ComunicacaoMapper.toResponse(salva)));
    }

    @GetMapping
    @Operation(summary = "Listar avaliações de comunicação com paginação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de avaliações recuperada"),
            @ApiResponse(responseCode = "204", description = "Nenhuma avaliação encontrada", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<PageResponse<ComunicacaoResponseDTO>>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Listando avaliações - página {} tamanho {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<ComunicacaoModel> lista = service.listar(pageable);

        List<ComunicacaoResponseDTO> content = lista.getContent().stream()
                .map(ComunicacaoMapper::toResponse)
                .toList();

        PageResponse<ComunicacaoResponseDTO> response = new PageResponse<>();
        response.setContent(content);
        response.setPage(lista.getNumber());
        response.setSize(lista.getSize());
        response.setTotalElements(lista.getTotalElements());
        response.setTotalPages(lista.getTotalPages());
        response.setLast(lista.isLast());

        if (lista.isEmpty()) {
            log.warn("Nenhuma avaliação de comunicação encontrada");
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Nenhuma avaliação encontrada", response));
        }

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Lista de avaliações recuperada", response));
    }

    @GetMapping("/by-anon/{anonId}")
    @Operation(summary = "Listar avaliações por usuarioAnonimoId (paginação)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registros encontrados"),
            @ApiResponse(responseCode = "204", description = "Nenhum registro encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<PageResponse<ComunicacaoResponseDTO>>> listarPorUsuario(
            @PathVariable String anonId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Listando avaliações do usuário {} - page {}, size {}", anonId, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<ComunicacaoModel> resultados = service.listarPorUsuario(anonId, pageable);

        List<ComunicacaoResponseDTO> content = resultados.getContent().stream()
                .map(ComunicacaoMapper::toResponse)
                .toList();

        PageResponse<ComunicacaoResponseDTO> response = new PageResponse<>();
        response.setContent(content);
        response.setPage(resultados.getNumber());
        response.setSize(resultados.getSize());
        response.setTotalElements(resultados.getTotalElements());
        response.setTotalPages(resultados.getTotalPages());
        response.setLast(resultados.isLast());

        if (resultados.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Nenhum registro encontrado", response));
        }

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Registros encontrados", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar avaliação por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avaliação encontrada"),
            @ApiResponse(responseCode = "404", description = "Avaliação não encontrada", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<ComunicacaoResponseDTO>> buscarPorId(@PathVariable String id) {
        log.info("Buscando avaliação ID {}", id);

        ComunicacaoModel comunicacaoModel = service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avaliação com id " + id + " não encontrada"));

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Avaliação encontrada",
                ComunicacaoMapper.toResponse(comunicacaoModel)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar avaliação de comunicação", description = "Atualiza uma avaliação de comunicação existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avaliação atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content),
            @ApiResponse(responseCode = "404", description = "Avaliação não encontrada", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<ComunicacaoResponseDTO>> atualizar(
            @PathVariable String id,
            @Valid @RequestBody ComunicacaoRequestDTO dto) {
        log.info("Iniciando atualizar(String, ComunicacaoRequestDTO) com id: {}, dto: {}", id, dto);

        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avaliação com id " + id + " não encontrada"));

        ComunicacaoModel registroAtualizado = ComunicacaoMapper.toModel(dto);

        ComunicacaoModel registroSalvo = service.atualizar(id, registroAtualizado);

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Avaliação atualizada com sucesso",
                ComunicacaoMapper.toResponse(registroSalvo)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar avaliação por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Avaliação deletada com sucesso", content = @Content),
            @ApiResponse(responseCode = "404", description = "Avaliação não encontrada", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<Void>> deletar(@PathVariable String id) {
        log.info("Deletando avaliação ID {}", id);

        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avaliação com id " + id + " não encontrada"));

        service.deletar(id);
        log.info("Avaliação deletada com sucesso: {}", id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Avaliação deletada com sucesso", null));
    }

    // ===== NOVO ENDPOINT: métricas mensais =====
    @GetMapping("/metrics/month")
    @Operation(summary = "Métricas mensais da comunicação",
               description = "Agrega as respostas diárias do mês (1 por dia) e retorna a média mensal e a classificação.")
    public ResponseEntity<ApiResponseModel<MetricsMensaisDTO>> metricsMensais(
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes) {

        MetricsMensaisDTO metrics = service.metricsDoMes(ano, mes);
        return ResponseEntity.ok(
                new ApiResponseModel<>(LocalDateTime.now(), 200, "Métricas calculadas com sucesso", metrics)
        );
    }
}

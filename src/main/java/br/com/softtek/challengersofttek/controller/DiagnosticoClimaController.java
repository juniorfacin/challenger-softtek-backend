package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.diagnosticoClima.DiagnosticoClimaRequestDTO;
import br.com.softtek.challengersofttek.dto.diagnosticoClima.DiagnosticoClimaResponseDTO;
import br.com.softtek.challengersofttek.dto.metrics.MetricsMensaisDTO;
import br.com.softtek.challengersofttek.exception.ResourceNotFoundException;
import br.com.softtek.challengersofttek.mapper.DiagnosticoClimaMapper;
import br.com.softtek.challengersofttek.model.ApiResponseModel;
import br.com.softtek.challengersofttek.model.DiagnosticoClimaModel;
import br.com.softtek.challengersofttek.model.PageResponse;
import br.com.softtek.challengersofttek.service.DiagnosticoClimaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
@RequestMapping("/api/v1/diagnosticos-clima")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Diagnóstico de Clima", description = "Avaliações de clima organizacional")
public class DiagnosticoClimaController {

    private final DiagnosticoClimaService service;

    @PostMapping
    @Operation(summary = "Criar diagnóstico de clima")
    @ApiResponse(responseCode = "201", description = "Criado com sucesso")
    public ResponseEntity<ApiResponseModel<DiagnosticoClimaResponseDTO>> criar(
            @Valid @RequestBody DiagnosticoClimaRequestDTO dto) {

        log.info("Criando diagnóstico de clima: {}", dto);
        DiagnosticoClimaModel salvo = service.salvar(DiagnosticoClimaMapper.toModel(dto));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 201, "Diagnóstico criado com sucesso",
                        DiagnosticoClimaMapper.toResponse(salvo)));
    }

    @GetMapping
    @Operation(summary = "Listar diagnósticos de clima (paginação)")
    public ResponseEntity<ApiResponseModel<PageResponse<DiagnosticoClimaResponseDTO>>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<DiagnosticoClimaModel> lista = service.listar(pageable);

        List<DiagnosticoClimaResponseDTO> content = lista.getContent()
                .stream().map(DiagnosticoClimaMapper::toResponse).toList();

        PageResponse<DiagnosticoClimaResponseDTO> response = new PageResponse<>();
        response.setContent(content);
        response.setPage(lista.getNumber());
        response.setSize(lista.getSize());
        response.setTotalElements(lista.getTotalElements());
        response.setTotalPages(lista.getTotalPages());
        response.setLast(lista.isLast());

        if (lista.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Nenhum diagnóstico encontrado", response));
        }

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Lista recuperada", response));
    }

    @GetMapping("/by-anon/{anonId}")
    @Operation(summary = "Listar diagnósticos por usuarioAnonimoId (paginação)")
    public ResponseEntity<ApiResponseModel<PageResponse<DiagnosticoClimaResponseDTO>>> listarPorUsuario(
            @PathVariable String anonId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<DiagnosticoClimaModel> resultados = service.listarPorUsuario(anonId, pageable);

        List<DiagnosticoClimaResponseDTO> content = resultados.getContent()
                .stream().map(DiagnosticoClimaMapper::toResponse).toList();

        PageResponse<DiagnosticoClimaResponseDTO> response = new PageResponse<>(
                content,
                resultados.getNumber(),
                resultados.getSize(),
                resultados.getTotalElements(),
                resultados.getTotalPages(),
                resultados.isLast()
        );

        if (resultados.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Nenhum registro encontrado", response));
        }

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Registros encontrados", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar diagnóstico por ID")
    public ResponseEntity<ApiResponseModel<DiagnosticoClimaResponseDTO>> buscarPorId(@PathVariable String id) {
        DiagnosticoClimaModel encontrado = service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnóstico com id " + id + " não encontrado"));

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Diagnóstico encontrado",
                DiagnosticoClimaMapper.toResponse(encontrado)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar diagnóstico de clima", description = "Atualiza um diagnóstico de clima existente.")
    @ApiResponse(responseCode = "200", description = "Diagnóstico atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Diagnóstico não encontrado")
    @ApiResponse(responseCode = "400", description = "Requisição inválida")
    public ResponseEntity<ApiResponseModel<DiagnosticoClimaResponseDTO>> atualizar(
            @PathVariable String id,
            @Valid @RequestBody DiagnosticoClimaRequestDTO dto) {
        log.info("Iniciando atualizar(String, DiagnosticoClimaRequestDTO) com id: {}, dto: {}", id, dto);

        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnóstico com id " + id + " não encontrado"));

        DiagnosticoClimaModel registroAtualizado = DiagnosticoClimaMapper.toModel(dto);

        DiagnosticoClimaModel registroSalvo = service.atualizar(id, registroAtualizado);

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Diagnóstico atualizado com sucesso",
                DiagnosticoClimaMapper.toResponse(registroSalvo)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar diagnóstico por ID")
    public ResponseEntity<ApiResponseModel<Void>> deletar(@PathVariable String id) {
        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnóstico com id " + id + " não encontrado"));

        service.deletar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Diagnóstico deletado com sucesso", null));
    }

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

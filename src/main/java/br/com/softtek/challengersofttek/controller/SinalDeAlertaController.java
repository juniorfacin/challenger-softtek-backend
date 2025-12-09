package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.metrics.SinaisAlertaMensaisDTO;
import br.com.softtek.challengersofttek.dto.sinalDeAlerta.SinalDeAlertaRequestDTO;
import br.com.softtek.challengersofttek.dto.sinalDeAlerta.SinalDeAlertaResponseDTO;
import br.com.softtek.challengersofttek.exception.ResourceNotFoundException;
import br.com.softtek.challengersofttek.mapper.SinalDeAlertaMapper;
import br.com.softtek.challengersofttek.model.ApiResponseModel;
import br.com.softtek.challengersofttek.model.PageResponse;
import br.com.softtek.challengersofttek.model.SinalDeAlertaModel;
import br.com.softtek.challengersofttek.service.SinalDeAlertaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/sinais")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Sinais de Alerta", description = "Gerenciamento dos sinais de alerta")
public class SinalDeAlertaController {

    private final SinalDeAlertaService service;

    @GetMapping("/ping")
    public String ping() {
        return "ok";
    }

    @PostMapping
    @Operation(summary = "Criar um sinal de alerta")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Sinal de alerta criado com sucesso",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\n" +
                    "  \"timestamp\": \"2025-09-10T18:41:20.123\",\n" +
                    "  \"status\": 201,\n" +
                    "  \"message\": \"Sinal de alerta criado com sucesso\",\n" +
                    "  \"data\": {\n" +
                    "    \"id\": \"123\",\n" +
                    "    \"sintoma\": 5,\n" +
                    "    \"saudeMental\": 5,\n" +
                    "    \"usuarioAnonimoId\": \"anon-abc\",\n" +
                    "    \"createdAt\": \"2025-09-10T18:41:20.123Z\",\n" +
                    "    \"updatedAt\": \"2025-09-10T18:41:20.123Z\"\n" +
                    "  }\n" +
                    "}"))),
        @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<SinalDeAlertaResponseDTO>> salvar(
            @Valid @RequestBody SinalDeAlertaRequestDTO dto) {

        log.info("Criando sinal de alerta: {}", dto);
        SinalDeAlertaModel novo = SinalDeAlertaMapper.toModel(dto);
        SinalDeAlertaModel salvo = service.salvar(novo);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 201, "Sinal de alerta criado com sucesso",
                        SinalDeAlertaMapper.toResponse(salvo)));
    }

    @GetMapping
    @Operation(summary = "Listar sinais de alerta (paginação)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista recuperada"),
        @ApiResponse(responseCode = "204", description = "Nenhum registro encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<PageResponse<SinalDeAlertaResponseDTO>>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Listando sinais de alerta - página {} tamanho {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<SinalDeAlertaModel> lista = service.listar(pageable);

        List<SinalDeAlertaResponseDTO> content = lista.getContent().stream()
                .map(SinalDeAlertaMapper::toResponse)
                .collect(Collectors.toList());

        PageResponse<SinalDeAlertaResponseDTO> response = new PageResponse<SinalDeAlertaResponseDTO>(
                content,
                lista.getNumber(),
                lista.getSize(),
                lista.getTotalElements(),
                lista.getTotalPages(),
                lista.isLast()
        );

        if (lista.isEmpty()) {
            log.warn("Nenhum sinal de alerta encontrado");
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Nenhum sinal de alerta encontrado", response));
        }

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Lista recuperada", response));
    }

    @GetMapping("/by-anon/{anonId}")
    @Operation(summary = "Listar sinais de alerta por usuarioAnonimoId (paginação)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Registros encontrados"),
        @ApiResponse(responseCode = "204", description = "Nenhum registro encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<PageResponse<SinalDeAlertaResponseDTO>>> listarPorUsuario(
            @PathVariable String anonId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Buscando sinais de alerta do usuário {}", anonId);

        Pageable pageable = PageRequest.of(page, size);
        Page<SinalDeAlertaModel> resultados = service.listarPorUsuario(anonId, pageable);

        List<SinalDeAlertaResponseDTO> content = resultados.getContent()
                .stream()
                .map(SinalDeAlertaMapper::toResponse)
                .toList();

        PageResponse<SinalDeAlertaResponseDTO> response = new PageResponse<SinalDeAlertaResponseDTO>(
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

        return ResponseEntity.ok(
                new ApiResponseModel<>(LocalDateTime.now(), 200, "Registros encontrados", response)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar sinal de alerta por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Registro encontrado"),
        @ApiResponse(responseCode = "404", description = "Registro não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<SinalDeAlertaResponseDTO>> buscarPorId(@PathVariable String id) {
        log.info("Buscando sinal de alerta ID {}", id);

        SinalDeAlertaModel sinal = service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro com id " + id + " não encontrado"));

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Registro encontrado",
                SinalDeAlertaMapper.toResponse(sinal)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar sinal de alerta", description = "Atualiza um sinal de alerta existente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sinal de alerta atualizado com sucesso",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\n" +
                    "  \"timestamp\": \"2025-09-10T18:41:20.123\",\n" +
                    "  \"status\": 200,\n" +
                    "  \"message\": \"Sinal de alerta atualizado com sucesso\",\n" +
                    "  \"data\": {\n" +
                    "    \"id\": \"123\",\n" +
                    "    \"sintoma\": 3,\n" +
                    "    \"saudeMental\": 4,\n" +
                    "    \"usuarioAnonimoId\": \"anon-abc\",\n" +
                    "    \"createdAt\": \"2025-09-10T18:41:20.123Z\",\n" +
                    "    \"updatedAt\": \"2025-09-10T18:41:20.123Z\"\n" +
                    "  }\n" +
                    "}"))),
        @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content),
        @ApiResponse(responseCode = "404", description = "Registro não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<SinalDeAlertaResponseDTO>> atualizar(
            @PathVariable String id,
            @Valid @RequestBody SinalDeAlertaRequestDTO dto) {
        log.info("Iniciando atualizar(String, SinalDeAlertaRequestDTO) com id: {}, dto: {}", id, dto);

        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro com id " + id + " não encontrado"));

        SinalDeAlertaModel registroAtualizado = SinalDeAlertaMapper.toModel(dto);

        SinalDeAlertaModel registroSalvo = service.atualizar(id, registroAtualizado);

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Sinal de alerta atualizado com sucesso",
                SinalDeAlertaMapper.toResponse(registroSalvo)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar sinal de alerta por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Registro deletado com sucesso", content = @Content),
        @ApiResponse(responseCode = "404", description = "Registro não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<Void>> deletar(@PathVariable String id) {
        log.info("Deletando sinal de alerta ID {}", id);

        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro com id " + id + " não encontrado"));

        service.deletar(id);
        log.info("Registro deletado com sucesso: {}", id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Registro deletado com sucesso", null));
    }

        @GetMapping("/metrics/month")
    @Operation(
        summary = "Métricas mensais (Sinais de Alerta)",
        description = "Retorna distribuição por opção, modo e intensidade de cada pergunta do módulo."
    )
    public ResponseEntity<ApiResponseModel<SinaisAlertaMensaisDTO>> metricsMensais(
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes) {

        SinaisAlertaMensaisDTO metrics = service.metricsDoMes(ano, mes);
        return ResponseEntity.ok(
            new ApiResponseModel<>(LocalDateTime.now(), 200, "Métricas calculadas com sucesso", metrics)
        );
    }

}

package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.metrics.MetricsMensaisDTO;
import br.com.softtek.challengersofttek.dto.relacaoLideranca.RelacaoLiderancaRequestDTO;
import br.com.softtek.challengersofttek.dto.relacaoLideranca.RelacaoLiderancaResponseDTO;
import br.com.softtek.challengersofttek.exception.ResourceNotFoundException;
import br.com.softtek.challengersofttek.mapper.RelacaoLiderancaMapper;
import br.com.softtek.challengersofttek.model.ApiResponseModel;
import br.com.softtek.challengersofttek.model.PageResponse;
import br.com.softtek.challengersofttek.model.RelacaoLiderancaModel;
import br.com.softtek.challengersofttek.service.RelacaoLiderancaService;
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
@RequestMapping("/api/v1/liderancas")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Relação com a Liderança", description = "Avaliações de relacionamento com a liderança")
public class RelacaoLiderancaController {

    private final RelacaoLiderancaService service;

    @GetMapping("/ping")
    public String ping() {
        return "ok";
    }

    @PostMapping
    @Operation(summary = "Criar registro de relação com a liderança")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Registro criado com sucesso",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(value = "{\n" +
                                    "  \"timestamp\": \"2025-09-10T18:41:20.123\",\n" +
                                    "  \"status\": 201,\n" +
                                    "  \"message\": \"Registro criado com sucesso\",\n" +
                                    "  \"data\": {\n" +
                                    "    \"id\": \"123\",\n" +
                                    "    \"interesseBemEstar\": 5,\n" +
                                    "    \"disponivelParaOuvir\": 4,\n" +
                                    "    \"confortoParaReportar\": 4,\n" +
                                    "    \"reconheceEntregas\": 5,\n" +
                                    "    \"confiancaTransparencia\": 5,\n" +
                                    "    \"media\": 4.6,\n" +
                                    "    \"classificacao\": \"Ambiente Saudável\"\n" +
                                    "  }\n" +
                                    "}"))),
            @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<RelacaoLiderancaResponseDTO>> salvar(
            @Valid @RequestBody RelacaoLiderancaRequestDTO dto) {

        log.info("Criando relação com a liderança: {}", dto);
        RelacaoLiderancaModel novo = RelacaoLiderancaMapper.toModel(dto);
        RelacaoLiderancaModel salvo = service.salvar(novo);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 201, "Registro criado com sucesso",
                        RelacaoLiderancaMapper.toResponse(salvo)));
    }

    @GetMapping
    @Operation(summary = "Listar registros (paginação)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista recuperada"),
            @ApiResponse(responseCode = "204", description = "Nenhum registro encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<PageResponse<RelacaoLiderancaResponseDTO>>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Listando relações com a liderança - página {} tamanho {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<RelacaoLiderancaModel> lista = service.listar(pageable);

        List<RelacaoLiderancaResponseDTO> content = lista.getContent().stream()
                .map(RelacaoLiderancaMapper::toResponse)
                .collect(Collectors.toList());

        PageResponse<RelacaoLiderancaResponseDTO> response = new PageResponse<>(
                content,
                lista.getNumber(),
                lista.getSize(),
                lista.getTotalElements(),
                lista.getTotalPages(),
                lista.isLast()
        );

        if (lista.isEmpty()) {
            log.warn("Nenhum registro de liderança encontrado");
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Nenhum registro encontrado", response));
        }

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Lista recuperada", response));
    }

    @GetMapping("/by-anon/{anonId}")
@Operation(summary = "Listar registros por usuarioAnonimoId (paginação)")
@ApiResponses({
    @ApiResponse(responseCode = "200", description = "Registros encontrados"),
    @ApiResponse(responseCode = "204", description = "Nenhum registro encontrado", content = @Content)
})
public ResponseEntity<ApiResponseModel<PageResponse<RelacaoLiderancaResponseDTO>>> listarPorUsuario(
        @PathVariable String anonId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
) {
    log.info("Buscando registros do usuario {}", anonId);

    Pageable pageable = PageRequest.of(page, size);
    Page<RelacaoLiderancaModel> resultados = service.listarPorUsuario(anonId, pageable);

    List<RelacaoLiderancaResponseDTO> content = resultados.getContent()
            .stream()
            .map(RelacaoLiderancaMapper::toResponse)
            .toList();

    PageResponse<RelacaoLiderancaResponseDTO> response = new PageResponse<>(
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
    @Operation(summary = "Buscar registro por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro encontrado"),
            @ApiResponse(responseCode = "404", description = "Registro não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<RelacaoLiderancaResponseDTO>> buscarPorId(@PathVariable String id) {
        log.info("Buscando registro de liderança ID {}", id);

        RelacaoLiderancaModel registro = service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro com id " + id + " não encontrado"));

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Registro encontrado",
                RelacaoLiderancaMapper.toResponse(registro)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar registro de relação com liderança", description = "Atualiza um registro de relação com liderança existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro atualizado com sucesso",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(value = "{\n" +
                                    "  \"timestamp\": \"2025-09-10T18:41:20.123\",\n" +
                                    "  \"status\": 200,\n" +
                                    "  \"message\": \"Registro atualizado com sucesso\",\n" +
                                    "  \"data\": {\n" +
                                    "    \"id\": \"123\",\n" +
                                    "    \"interesseBemEstar\": 4,\n" +
                                    "    \"disponivelParaOuvir\": 5,\n" +
                                    "    \"confortoParaReportar\": 3,\n" +
                                    "    \"reconheceEntregas\": 4,\n" +
                                    "    \"confiancaTransparencia\": 4,\n" +
                                    "    \"media\": 4.0,\n" +
                                    "    \"classificacao\": \"Ambiente Saudável\"\n" +
                                    "  }\n" +
                                    "}"))),
            @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content),
            @ApiResponse(responseCode = "404", description = "Registro não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<RelacaoLiderancaResponseDTO>> atualizar(
            @PathVariable String id,
            @Valid @RequestBody RelacaoLiderancaRequestDTO dto) {
        log.info("Iniciando atualizar(String, RelacaoLiderancaRequestDTO) com id: {}, dto: {}", id, dto);

        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro com id " + id + " não encontrado"));

        RelacaoLiderancaModel registroAtualizado = RelacaoLiderancaMapper.toModel(dto);

        RelacaoLiderancaModel registroSalvo = service.atualizar(id, registroAtualizado);

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Registro atualizado com sucesso",
                RelacaoLiderancaMapper.toResponse(registroSalvo)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar registro por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Registro deletado com sucesso", content = @Content),
            @ApiResponse(responseCode = "404", description = "Registro não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<Void>> deletar(@PathVariable String id) {
        log.info("Deletando liderança ID {}", id);

        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro com id " + id + " não encontrado"));

        service.deletar(id);
        log.info("Registro deletado com sucesso: {}", id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Registro deletado com sucesso", null));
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
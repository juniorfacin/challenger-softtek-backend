package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.mapeamentoRisco.MapeamentoRiscoRequestDTO;
import br.com.softtek.challengersofttek.dto.mapeamentoRisco.MapeamentoRiscoResponseDTO;
import br.com.softtek.challengersofttek.dto.metrics.MapeamentoRiscoMensalDTO;
import br.com.softtek.challengersofttek.exception.ResourceNotFoundException;
import br.com.softtek.challengersofttek.mapper.MapeamentoRiscoMapper;
import br.com.softtek.challengersofttek.model.ApiResponseModel;
import br.com.softtek.challengersofttek.model.MapeamentoRiscoModel;
import br.com.softtek.challengersofttek.model.PageResponse;
import br.com.softtek.challengersofttek.service.MapeamentoRiscoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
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
@RequestMapping("/api/v1/mapeamentos")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Mapeamentos de Risco", description = "Gerenciamento de mapeamentos de risco")
public class MapeamentoRiscoController {

    private final MapeamentoRiscoService service;

    @GetMapping("/ping")
    public String ping() {
        return "ok";
    }

    @PostMapping
    @Operation(summary = "Criar mapeamento de risco")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Mapeamento criado com sucesso",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\n" +
                    "  \"timestamp\": \"2025-09-10T18:41:20.123\",\n" +
                    "  \"status\": 201,\n" +
                    "  \"message\": \"Mapeamento criado com sucesso\",\n" +
                    "  \"data\": {\n" +
                    "    \"id\": \"123\",\n" +
                    "    \"emojiDoDia\": 4,\n" +
                    "    \"sentimentoHoje\": 5,\n" +
                    "    \"usuarioAnonimoId\": \"anon-xyz\",\n" +
                    "    \"createdAt\": \"2025-09-10T18:41:20.123Z\",\n" +
                    "    \"updatedAt\": \"2025-09-10T18:41:20.123Z\"\n" +
                    "  }\n" +
                    "}"))),
        @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<MapeamentoRiscoResponseDTO>> salvar(
            @Valid @RequestBody MapeamentoRiscoRequestDTO dto) {

        log.info("Criando mapeamento de risco: {}", dto);
        MapeamentoRiscoModel novo = MapeamentoRiscoMapper.toModel(dto);
        MapeamentoRiscoModel salvo = service.salvar(novo);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 201, "Mapeamento criado com sucesso",
                        MapeamentoRiscoMapper.toResponse(salvo)));
    }

    @GetMapping
    @Operation(summary = "Listar mapeamentos de risco (paginação)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista recuperada"),
        @ApiResponse(responseCode = "204", description = "Nenhum registro encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<PageResponse<MapeamentoRiscoResponseDTO>>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Listando mapeamentos - página {} tamanho {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<MapeamentoRiscoModel> lista = service.listar(pageable);

        List<MapeamentoRiscoResponseDTO> content = lista.getContent().stream()
                .map(MapeamentoRiscoMapper::toResponse)
                .collect(Collectors.toList());

        PageResponse<MapeamentoRiscoResponseDTO> response = new PageResponse<>(
                content,
                lista.getNumber(),
                lista.getSize(),
                lista.getTotalElements(),
                lista.getTotalPages(),
                lista.isLast()
        );

        if (lista.isEmpty()) {
            log.warn("Nenhum mapeamento encontrado");
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Nenhum mapeamento encontrado", response));
        }

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Lista de mapeamentos recuperada", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar mapeamento por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Mapeamento encontrado"),
        @ApiResponse(responseCode = "404", description = "Mapeamento não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<MapeamentoRiscoResponseDTO>> buscarPorId(@PathVariable String id) {
        log.info("Buscando mapeamento ID {}", id);
        MapeamentoRiscoModel mapeamento = service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mapeamento com id " + id + " não encontrado"));
        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Mapeamento encontrado",
                MapeamentoRiscoMapper.toResponse(mapeamento)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar mapeamento de risco", description = "Atualiza um mapeamento de risco existente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Mapeamento atualizado com sucesso",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(value = "{\n" +
                    "  \"timestamp\": \"2025-09-10T18:41:20.123\",\n" +
                    "  \"status\": 200,\n" +
                    "  \"message\": \"Mapeamento atualizado com sucesso\",\n" +
                    "  \"data\": {\n" +
                    "    \"id\": \"123\",\n" +
                    "    \"emojiDoDia\": 3,\n" +
                    "    \"sentimentoHoje\": 4,\n" +
                    "    \"usuarioAnonimoId\": \"anon-xyz\",\n" +
                    "    \"createdAt\": \"2025-09-10T18:41:20.123Z\",\n" +
                    "    \"updatedAt\": \"2025-09-10T18:41:20.123Z\"\n" +
                    "  }\n" +
                    "}"))),
        @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content),
        @ApiResponse(responseCode = "404", description = "Mapeamento não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<MapeamentoRiscoResponseDTO>> atualizar(
            @PathVariable String id,
            @Valid @RequestBody MapeamentoRiscoRequestDTO dto) {
        log.info("Iniciando atualizar(String, MapeamentoRiscoRequestDTO) com id: {}, dto: {}", id, dto);

        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mapeamento com id " + id + " não encontrado"));

        MapeamentoRiscoModel registroAtualizado = MapeamentoRiscoMapper.toModel(dto);

        MapeamentoRiscoModel registroSalvo = service.atualizar(id, registroAtualizado);

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Mapeamento atualizado com sucesso",
                MapeamentoRiscoMapper.toResponse(registroSalvo)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar mapeamento por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Mapeamento deletado com sucesso", content = @Content),
        @ApiResponse(responseCode = "404", description = "Mapeamento não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<Void>> deletar(@PathVariable String id) {
        log.info("Deletando mapeamento ID {}", id);
        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mapeamento com id " + id + " não encontrado"));
        service.deletar(id);
        log.info("Mapeamento deletado com sucesso: {}", id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Mapeamento deletado com sucesso", null));
    }

     // ===== NOVO ENDPOINT: métricas do mês =====
    @GetMapping("/metrics/month")
    @Operation(summary = "Métricas mensais (Mapeamento de Riscos)",
               description = "Retorna a média mensal/anual e o nível de classificação.")
    public ResponseEntity<ApiResponseModel<MapeamentoRiscoMensalDTO>> metricsMensais(
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes) {

        MapeamentoRiscoMensalDTO metrics = service.metricsDoMes(ano, mes);
        return ResponseEntity.ok(
                new ApiResponseModel<>(LocalDateTime.now(), 200, "Métricas calculadas com sucesso", metrics)
        );
    }
}

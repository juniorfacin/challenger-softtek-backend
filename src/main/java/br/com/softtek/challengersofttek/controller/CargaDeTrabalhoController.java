package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.cargaDeTrabalho.CargaDeTrabalhoRequestDTO;
import br.com.softtek.challengersofttek.dto.cargaDeTrabalho.CargaDeTrabalhoResponseDTO;
import br.com.softtek.challengersofttek.dto.metrics.CargaTrabalhoMensaisDTO;
import br.com.softtek.challengersofttek.exception.ResourceNotFoundException;
import br.com.softtek.challengersofttek.mapper.CargaDeTrabalhoMapper;
import br.com.softtek.challengersofttek.model.ApiResponseModel;
import br.com.softtek.challengersofttek.model.CargaDeTrabalhoModel;
import br.com.softtek.challengersofttek.model.PageResponse;
import br.com.softtek.challengersofttek.service.CargaDeTrabalhoService;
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

@RestController
@RequestMapping("/api/v1/carga-trabalho")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Fatores de Carga de Trabalho", description = "Gerenciamento de fatores de carga de trabalho")
public class CargaDeTrabalhoController {

    private final CargaDeTrabalhoService service;

    @PostMapping
    @Operation(summary = "Criar fator de carga de trabalho", description = "Cria um novo fator de carga de trabalho.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Fator criado com sucesso",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(value = "{\n" +
                                    "  \"timestamp\": \"2025-09-12T17:32:00.123\",\n" +
                                    "  \"status\": 201,\n" +
                                    "  \"message\": \"Fator criado com sucesso\",\n" +
                                    "  \"data\": {\n" +
                                    "    \"id\": \"456\",\n" +
                                    "    \"avaliacaoCarga\": 4,\n" +
                                    "    \"impactoQualidadeVida\": 3,\n" +
                                    "    \"horasExtras\": 2\n" +
                                    "  }\n" +
                                    "}"))),
            @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<CargaDeTrabalhoResponseDTO>> criar(@Valid @RequestBody CargaDeTrabalhoRequestDTO dto) {
        log.info("Iniciando criar(CargaDeTrabalhoRequestDTO) com dto: {}", dto);

        CargaDeTrabalhoModel novo = CargaDeTrabalhoMapper.toModel(dto);
        CargaDeTrabalhoModel salvo = service.salvar(novo);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 201, "Fator criado com sucesso",
                        CargaDeTrabalhoMapper.toResponse(salvo)));
    }

    @GetMapping
    @Operation(summary = "Listar fatores de carga de trabalho (paginação)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de fatores recuperada"),
            @ApiResponse(responseCode = "204", description = "Nenhum fator encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<PageResponse<CargaDeTrabalhoResponseDTO>>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Listando fatores - página {} tamanho {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<CargaDeTrabalhoModel> lista = service.listar(pageable);

        List<CargaDeTrabalhoResponseDTO> content = lista.getContent().stream()
                .map(CargaDeTrabalhoMapper::toResponse)
                .toList();

        PageResponse<CargaDeTrabalhoResponseDTO> response = new PageResponse<>();
        response.setContent(content);
        response.setPage(lista.getNumber());
        response.setSize(lista.getSize());
        response.setTotalElements(lista.getTotalElements());
        response.setTotalPages(lista.getTotalPages());
        response.setLast(lista.isLast());

        if (lista.isEmpty()) {
            log.warn("Nenhum fator encontrado");
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Nenhum fator encontrado", response));
        }

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Lista de fatores recuperada", response));
    }

    @GetMapping("/by-anon/{anonId}")
    @Operation(summary = "Listar fatores por usuarioAnonimoId (paginação)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registros encontrados"),
            @ApiResponse(responseCode = "204", description = "Nenhum registro encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<PageResponse<CargaDeTrabalhoResponseDTO>>> listarPorUsuario(
            @PathVariable String anonId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Listando fatores do usuário {} - page {}, size {}", anonId, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<CargaDeTrabalhoModel> resultados = service.listarPorUsuario(anonId, pageable);

        List<CargaDeTrabalhoResponseDTO> content = resultados.getContent().stream()
                .map(CargaDeTrabalhoMapper::toResponse)
                .toList();

        PageResponse<CargaDeTrabalhoResponseDTO> response = new PageResponse<>();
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
    @Operation(summary = "Buscar fator por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fator encontrado"),
            @ApiResponse(responseCode = "404", description = "Fator não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<CargaDeTrabalhoResponseDTO>> buscarPorId(@PathVariable String id) {
        log.info("Buscando fator ID {}", id);

        CargaDeTrabalhoModel fator = service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fator com id " + id + " não encontrado"));

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Fator encontrado",
                CargaDeTrabalhoMapper.toResponse(fator)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar fator de carga de trabalho", description = "Atualiza um fator de carga de trabalho existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fator atualizado com sucesso",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(value = "{\n" +
                                    "  \"timestamp\": \"2025-09-12T17:32:00.123\",\n" +
                                    "  \"status\": 200,\n" +
                                    "  \"message\": \"Fator atualizado com sucesso\",\n" +
                                    "  \"data\": {\n" +
                                    "    \"id\": \"456\",\n" +
                                    "    \"avaliacaoCarga\": 3,\n" +
                                    "    \"impactoQualidadeVida\": 4,\n" +
                                    "    \"horasExtras\": 2\n" +
                                    "  }\n" +
                                    "}"))),
            @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content),
            @ApiResponse(responseCode = "404", description = "Fator não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<CargaDeTrabalhoResponseDTO>> atualizar(
            @PathVariable String id,
            @Valid @RequestBody CargaDeTrabalhoRequestDTO dto) {
        log.info("Iniciando atualizar(String, CargaDeTrabalhoRequestDTO) com id: {}, dto: {}", id, dto);
        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fator com id " + id + " não encontrado"));
        CargaDeTrabalhoModel registroAtualizado = CargaDeTrabalhoMapper.toModel(dto);
        CargaDeTrabalhoModel registroSalvo = service.atualizar(id, registroAtualizado);

        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Fator atualizado com sucesso",
                CargaDeTrabalhoMapper.toResponse(registroSalvo)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar fator por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Fator deletado com sucesso", content = @Content),
            @ApiResponse(responseCode = "404", description = "Fator não encontrado", content = @Content)
    })
    public ResponseEntity<ApiResponseModel<Void>> deletar(@PathVariable String id) {
        log.info("Deletando fator ID {}", id);

        service.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fator com id " + id + " não encontrado"));

        service.deletar(id);
        log.info("Fator deletado com sucesso: {}", id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 204, "Fator deletado com sucesso", null));
    }

      @GetMapping("/metrics/month")
    @Operation(
        summary = "Métricas mensais (Fatores de Carga de Trabalho)",
        description = "Distribuição por opção, modo e intensidade para as 3 perguntas do módulo."
    )
    public ResponseEntity<ApiResponseModel<CargaTrabalhoMensaisDTO>> metricsMensais(
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes) {

        CargaTrabalhoMensaisDTO metrics = service.metricsDoMes(ano, mes);
        return ResponseEntity.ok(
            new ApiResponseModel<>(LocalDateTime.now(), 200, "Métricas calculadas com sucesso", metrics)
        );
    }
}

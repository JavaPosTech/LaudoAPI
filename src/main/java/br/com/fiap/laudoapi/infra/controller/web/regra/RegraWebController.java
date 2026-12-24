package br.com.fiap.laudoapi.infra.controller.web.regra;

import br.com.fiap.laudoapi.core.controller.regra.RegraController;
import br.com.fiap.laudoapi.core.dto.regra.RegraDTO;
import br.com.fiap.laudoapi.core.dto.regra.VersaoRegrasDTO;
import br.com.fiap.laudoapi.infra.adapter.mapper.regra.RegraClassificacaoMapper;
import br.com.fiap.laudoapi.infra.controller.dto.regra.NovaVersaoRegrasRequest;
import br.com.fiap.laudoapi.infra.controller.web.ExemplosSwagger;
import br.com.fiap.laudoapi.infra.handler.dto.ErrorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/regras")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Regras", description = "Tabela de regras que classifica cada resultado de exame")
public class RegraWebController {

    private final Clock clock;
    private final RegraController regraController;

    @GetMapping
    @Operation(summary = "Lista as regras vigentes", description = "Devolve as regras de classificação vigentes na data informada, ordenadas por tipo de exame e resultado. Sem data, usa a data de hoje.")
    @ApiResponse(responseCode = "200", description = "Regras vigentes na data", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = RegraDTO.class)), examples = @ExampleObject(value = ExemplosSwagger.REGRAS)))
    @ApiResponse(responseCode = "400", description = "Data fora do formato yyyy-MM-dd", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_400)))
    @ApiResponse(responseCode = "401", description = "Sem token, token inválido ou vencido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_401)))
    public ResponseEntity<List<RegraDTO>> listarRegras(
            @Parameter(description = "Data de vigência no formato yyyy-MM-dd", example = "2026-12-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data
    ) {
        return ResponseEntity.ok(regraController.listarRegras(data != null ? data : LocalDate.now(clock)));
    }

    @PostMapping("/versoes")
    @Operation(summary = "Cria uma nova versão da tabela de regras", description = "Copia as regras vigentes, aplica as alterações e grava a versão N+1, que entra em vigor em vigenteDesde. A versão anterior termina no dia anterior. Laudos já classificados não mudam.")
    @ApiResponse(responseCode = "201", description = "Versão criada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = VersaoRegrasDTO.class), examples = @ExampleObject(value = ExemplosSwagger.VERSAO_REGRAS)))
    @ApiResponse(responseCode = "400", description = "Data no passado ou não posterior ao início da versão vigente, tipo de exame e resultado incompatíveis ou combinação repetida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_400)))
    @ApiResponse(responseCode = "401", description = "Sem token, token inválido ou vencido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_401)))
    @ApiResponse(responseCode = "403", description = "Papel diferente de GESTOR", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_403)))
    @ApiResponse(responseCode = "409", description = "Já existe uma versão futura", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_409_VERSAO)))
    public ResponseEntity<VersaoRegrasDTO> salvarVersaoRegras(@RequestBody @Valid NovaVersaoRegrasRequest request) {
        var alteracoes = request.alteracoes().stream().map(RegraClassificacaoMapper::toAlteracao).toList();
        var versao = regraController.salvarVersaoRegras(request.vigenteDesde(), alteracoes);

        return ResponseEntity.created(URI.create("/v1/regras?data=" + versao.vigenteDesde())).body(versao);
    }
}
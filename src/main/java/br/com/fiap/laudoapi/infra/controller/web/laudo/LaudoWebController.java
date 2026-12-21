package br.com.fiap.laudoapi.infra.controller.web.laudo;

import br.com.fiap.laudoapi.core.controller.laudo.LaudoController;
import br.com.fiap.laudoapi.core.dto.PaginaDTO;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoDTO;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoRecebidoDTO;
import br.com.fiap.laudoapi.infra.adapter.mapper.laudo.LaudoMapper;
import br.com.fiap.laudoapi.infra.adapter.mapper.usuario.UsuarioAutenticadoMapper;
import br.com.fiap.laudoapi.infra.controller.dto.laudo.FiltroLaudosRequest;
import br.com.fiap.laudoapi.infra.controller.dto.laudo.LaudoRequest;
import br.com.fiap.laudoapi.infra.controller.web.ExemplosSwagger;
import br.com.fiap.laudoapi.infra.handler.dto.ErrorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/laudos")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Laudos", description = "Recebimento e consulta dos laudos enviados pelos laboratórios")
public class LaudoWebController {

    private final LaudoController laudoController;

    @GetMapping
    @Operation(summary = "Lista os laudos recebidos", description = "Lista paginada dos laudos, do recebimento mais recente para o mais antigo. Os filtros são opcionais, e o período filtra a data do resultado com as duas pontas incluídas.")
    @ApiResponse(responseCode = "200", description = "Página de laudos no escopo do token", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PaginaDTO.class), examples = @ExampleObject(value = ExemplosSwagger.PAGINA_LAUDOS)))
    @ApiResponse(responseCode = "400", description = "Paginação fora dos limites, período invertido ou filtro fora do formato", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_400)))
    @ApiResponse(responseCode = "401", description = "Sem token, token inválido ou vencido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_401)))
    @ApiResponse(responseCode = "403", description = "Papel sem acesso a laudos (GESTOR) ou token sem o claim exigido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_403)))
    public ResponseEntity<PaginaDTO<LaudoDTO>> listarLaudos(@ParameterObject FiltroLaudosRequest filtro, @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(laudoController.listarLaudos(LaudoMapper.toFiltro(filtro), filtro.page(), filtro.size(), UsuarioAutenticadoMapper.toUsuario(jwt)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um laudo pelo ID", description = "Devolve o laudo com a classificação e a conduta. O CNS da paciente aparece só mascarado.")
    @ApiResponse(responseCode = "200", description = "Laudo encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = LaudoDTO.class), examples = @ExampleObject(value = ExemplosSwagger.LAUDO)))
    @ApiResponse(responseCode = "400", description = "ID fora do formato UUID", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_400)))
    @ApiResponse(responseCode = "401", description = "Sem token, token inválido ou vencido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_401)))
    @ApiResponse(responseCode = "403", description = "Laudo fora do laboratório, da unidade ou do município do token", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_403)))
    @ApiResponse(responseCode = "404", description = "Laudo não encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_404)))
    public ResponseEntity<LaudoDTO> buscarLaudo(@Parameter(description = "ID do laudo", example = "c41e9a0b-7d2f-4f5e-8a61-0b9e3c2d1f77") @PathVariable UUID id, @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(laudoController.buscarLaudo(id, UsuarioAutenticadoMapper.toUsuario(jwt)));
    }

    @PostMapping
    @Operation(summary = "Recebe um laudo de exame", description = "Valida, classifica pela regra vigente na data do resultado e grava o laudo. Responde 202 porque a publicação do achado é assíncrona. Sem regra vigente, o laudo fica RECEBIDO, sem classificação.")
    @ApiResponse(responseCode = "202", description = "Laudo novo recebido e classificado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = LaudoRecebidoDTO.class), examples = @ExampleObject(value = ExemplosSwagger.LAUDO_RECEBIDO)))
    @ApiResponse(responseCode = "200", description = "Reenvio idêntico de um laudo já recebido: devolve o laudo gravado, sem gravar de novo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = LaudoRecebidoDTO.class), examples = @ExampleObject(value = ExemplosSwagger.LAUDO_REENVIADO)))
    @ApiResponse(responseCode = "400", description = "Campo ausente ou fora do formato, ou resultado incompatível com o exame", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_400)))
    @ApiResponse(responseCode = "401", description = "Sem token, token inválido ou vencido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_401)))
    @ApiResponse(responseCode = "403", description = "Papel diferente de LABORATORIO ou laboratorioCnes diferente do cnes do token", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_403)))
    @ApiResponse(responseCode = "409", description = "Mesmo protocolo do mesmo laboratório com dados diferentes", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_409_LAUDO)))
    public ResponseEntity<LaudoRecebidoDTO> salvarLaudo(@RequestBody @Valid LaudoRequest request, @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        var laudoRecebido = laudoController.salvarLaudo(LaudoMapper.toDomain(request), UsuarioAutenticadoMapper.toUsuario(jwt));

        return laudoRecebido.reenvio() ? ResponseEntity.ok(laudoRecebido) : ResponseEntity.accepted().body(laudoRecebido);
    }
}
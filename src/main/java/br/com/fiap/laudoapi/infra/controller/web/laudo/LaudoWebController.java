package br.com.fiap.laudoapi.infra.controller.web.laudo;

import br.com.fiap.laudoapi.core.controller.laudo.LaudoController;
import br.com.fiap.laudoapi.core.dto.PaginaDTO;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoDTO;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoRecebidoDTO;
import br.com.fiap.laudoapi.infra.adapter.mapper.laudo.LaudoMapper;
import br.com.fiap.laudoapi.infra.adapter.mapper.usuario.UsuarioAutenticadoMapper;
import br.com.fiap.laudoapi.infra.controller.dto.laudo.FiltroLaudosRequest;
import br.com.fiap.laudoapi.infra.controller.dto.laudo.LaudoRequest;
import br.com.fiap.laudoapi.infra.handler.dto.ErrorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
@Tag(name = "Laudos", description = "Recebimento e consulta dos laudos enviados pelos laboratórios")
public class LaudoWebController {

    private final LaudoController laudoController;

    @GetMapping
    @Operation(summary = "Lista os laudos recebidos", description = "Lista paginada dos laudos, do recebimento mais recente para o mais antigo. Os filtros são opcionais, e o período filtra a data do resultado com as duas pontas incluídas.")
    @ApiResponse(responseCode = "200", description = "Página de laudos")
    @ApiResponse(responseCode = "400", description = "Paginação fora dos limites, período invertido ou filtro fora do formato", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    public ResponseEntity<PaginaDTO<LaudoDTO>> listarLaudos(@ParameterObject FiltroLaudosRequest filtro, @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(laudoController.listarLaudos(LaudoMapper.toFiltro(filtro), filtro.page(), filtro.size(), UsuarioAutenticadoMapper.toUsuario(jwt)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um laudo pelo ID", description = "Devolve o laudo com a classificação e a conduta. O CNS da paciente aparece só mascarado.")
    @ApiResponse(responseCode = "200", description = "Laudo encontrado", content = @Content(schema = @Schema(implementation = LaudoDTO.class)))
    @ApiResponse(responseCode = "400", description = "ID fora do formato UUID", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    @ApiResponse(responseCode = "404", description = "Laudo não encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    public ResponseEntity<LaudoDTO> buscarLaudo(@Parameter(description = "ID do laudo", example = "c41e9a0b-7d2f-4f5e-8a61-0b9e3c2d1f77") @PathVariable UUID id, @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(laudoController.buscarLaudo(id, UsuarioAutenticadoMapper.toUsuario(jwt)));
    }

    @PostMapping
    @Operation(summary = "Recebe um laudo de exame", description = "Valida, classifica pela regra vigente na data do resultado e grava o laudo. Responde 202 porque a publicação do achado é assíncrona. Sem regra vigente, o laudo fica RECEBIDO, sem classificação.")
    @ApiResponse(responseCode = "202", description = "Laudo novo recebido e classificado", content = @Content(schema = @Schema(implementation = LaudoRecebidoDTO.class)))
    @ApiResponse(responseCode = "200", description = "Reenvio idêntico de um laudo já recebido: devolve o laudo gravado, sem gravar de novo", content = @Content(schema = @Schema(implementation = LaudoRecebidoDTO.class)))
    @ApiResponse(responseCode = "400", description = "Campo ausente ou fora do formato, ou resultado incompatível com o exame", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    @ApiResponse(responseCode = "409", description = "Mesmo protocolo do mesmo laboratório com dados diferentes", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    public ResponseEntity<LaudoRecebidoDTO> salvarLaudo(@RequestBody @Valid LaudoRequest request, @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        var laudoRecebido = laudoController.salvarLaudo(LaudoMapper.toDomain(request), UsuarioAutenticadoMapper.toUsuario(jwt));

        return laudoRecebido.reenvio() ? ResponseEntity.ok(laudoRecebido) : ResponseEntity.accepted().body(laudoRecebido);
    }
}
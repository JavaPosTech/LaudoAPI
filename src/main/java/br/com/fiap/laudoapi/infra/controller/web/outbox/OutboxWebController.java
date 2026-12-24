package br.com.fiap.laudoapi.infra.controller.web.outbox;

import br.com.fiap.laudoapi.core.controller.outbox.OutboxController;
import br.com.fiap.laudoapi.core.dto.outbox.ReprocessamentoOutboxDTO;
import br.com.fiap.laudoapi.infra.adapter.mapper.usuario.UsuarioAutenticadoMapper;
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
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/admin/outbox")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Administração", description = "Operações da gestão sobre a fila de eventos (outbox)")
public class OutboxWebController {

    private final OutboxController outboxController;

    @PostMapping("/reprocessar")
    @Operation(summary = "Reprocessa os eventos em FALHA", description = "Devolve para PENDENTE os eventos que esgotaram as 10 tentativas de publicação, com as tentativas zeradas. O publicador envia de novo na próxima rodada. O último erro fica guardado.")
    @ApiResponse(responseCode = "200", description = "Quantidade de eventos devolvidos para PENDENTE", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReprocessamentoOutboxDTO.class), examples = @ExampleObject(value = ExemplosSwagger.REPROCESSAMENTO_OUTBOX)))
    @ApiResponse(responseCode = "401", description = "Sem token, token inválido ou vencido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_401)))
    @ApiResponse(responseCode = "403", description = "Papel diferente de GESTOR", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_403)))
    public ResponseEntity<ReprocessamentoOutboxDTO> salvarReprocessamento(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(outboxController.salvarReprocessamento(UsuarioAutenticadoMapper.toUsuario(jwt)));
    }
}
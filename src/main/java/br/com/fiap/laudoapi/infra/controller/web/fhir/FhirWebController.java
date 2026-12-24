package br.com.fiap.laudoapi.infra.controller.web.fhir;

import br.com.fiap.laudoapi.core.controller.laudo.LaudoController;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoRecebidoDTO;
import br.com.fiap.laudoapi.infra.adapter.mapper.fhir.DiagnosticReportMapper;
import br.com.fiap.laudoapi.infra.adapter.mapper.laudo.LaudoMapper;
import br.com.fiap.laudoapi.infra.adapter.mapper.usuario.UsuarioAutenticadoMapper;
import br.com.fiap.laudoapi.infra.controller.web.ExemplosSwagger;
import br.com.fiap.laudoapi.infra.handler.dto.ErrorResponseDTO;
import ca.uhn.fhir.context.FhirContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.hl7.fhir.r4.model.DiagnosticReport;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/fhir")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "FHIR", description = "Recebimento de laudos no padrão HL7 FHIR R4, convertidos para o mesmo modelo do POST /v1/laudos")
public class FhirWebController {

    private final Validator validator;
    private final FhirContext fhirContext;
    private final LaudoController laudoController;

    @PostMapping(value = "/DiagnosticReport", consumes = {"application/fhir+json", "application/json"})
    @Operation(summary = "Recebe um laudo como DiagnosticReport FHIR R4", description = "Converte o DiagnosticReport para o modelo interno e segue o mesmo caminho do POST /v1/laudos: valida, classifica pela regra vigente na data do resultado e grava. O Patient vai em contained, o laboratório em performer e a unidade de referência em generalPractitioner, todos identificados pelo CNES.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(mediaType = "application/fhir+json", examples = @ExampleObject(value = ExemplosSwagger.DIAGNOSTIC_REPORT)))
    @ApiResponse(responseCode = "202", description = "Laudo novo recebido e classificado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = LaudoRecebidoDTO.class), examples = @ExampleObject(value = ExemplosSwagger.LAUDO_RECEBIDO)))
    @ApiResponse(responseCode = "200", description = "Reenvio idêntico de um laudo já recebido: devolve o laudo gravado, sem gravar de novo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = LaudoRecebidoDTO.class), examples = @ExampleObject(value = ExemplosSwagger.LAUDO_REENVIADO)))
    @ApiResponse(responseCode = "400", description = "Corpo que não é um DiagnosticReport FHIR R4, status diferente de final ou campo ausente ou fora do formato", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_400_FHIR)))
    @ApiResponse(responseCode = "401", description = "Sem token, token inválido ou vencido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_401)))
    @ApiResponse(responseCode = "403", description = "Papel diferente de LABORATORIO ou CNES do performer diferente do cnes do token", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_403)))
    @ApiResponse(responseCode = "409", description = "Mesmo protocolo do mesmo laboratório com dados diferentes", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = ExemplosSwagger.ERRO_409_LAUDO)))
    public ResponseEntity<LaudoRecebidoDTO> salvarDiagnosticReport(@RequestBody String corpo, @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        var report = fhirContext.newJsonParser().parseResource(DiagnosticReport.class, corpo);
        var request = DiagnosticReportMapper.toRequest(report);
        var violacoes = validator.validate(request);

        if (!violacoes.isEmpty()) {
            throw new ConstraintViolationException(violacoes);
        }

        var laudoRecebido = laudoController.salvarLaudo(LaudoMapper.toDomain(request), UsuarioAutenticadoMapper.toUsuario(jwt));

        return laudoRecebido.reenvio() ? ResponseEntity.ok(laudoRecebido) : ResponseEntity.accepted().body(laudoRecebido);
    }
}
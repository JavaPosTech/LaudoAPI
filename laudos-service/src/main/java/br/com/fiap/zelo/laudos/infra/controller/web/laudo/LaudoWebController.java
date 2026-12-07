package br.com.fiap.zelo.laudos.infra.controller.web.laudo;

import br.com.fiap.zelo.laudos.core.controller.laudo.LaudoController;
import br.com.fiap.zelo.laudos.core.dto.laudo.LaudoRecebidoDTO;
import br.com.fiap.zelo.laudos.infra.adapter.mapper.laudo.LaudoMapper;
import br.com.fiap.zelo.laudos.infra.controller.dto.laudo.LaudoRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/laudos")
@Tag(name = "Laudos", description = "Recebimento dos laudos enviados pelos laboratórios")
public class LaudoWebController {

    private final LaudoController laudoController;

    @PostMapping
    @Operation(summary = "Recebe um laudo de exame", description = "Valida e grava o laudo. A classificação e a publicação do achado acontecem depois do recebimento.")
    public ResponseEntity<LaudoRecebidoDTO> salvarLaudo(@RequestBody @Valid LaudoRequest request) {
        return ResponseEntity.accepted().body(laudoController.salvarLaudo(LaudoMapper.toDomain(request)));
    }
}
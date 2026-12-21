package br.com.fiap.laudoapi.core.usecase.regra.listar;

import br.com.fiap.laudoapi.core.dto.regra.RegraDTO;
import br.com.fiap.laudoapi.core.gateway.regra.RegraClassificacaoGateway;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
public class ListarRegrasUseCase {

    private final RegraClassificacaoGateway regraClassificacaoGateway;

    public List<RegraDTO> executar(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("A data de vigência é obrigatória!");
        }

        return regraClassificacaoGateway.findVigentesEm(data)
                .stream()
                .map(RegraDTO::de)
                .toList();
    }
}
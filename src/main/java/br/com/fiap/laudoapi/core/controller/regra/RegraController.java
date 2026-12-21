package br.com.fiap.laudoapi.core.controller.regra;

import br.com.fiap.laudoapi.core.dto.regra.AlteracaoRegraDTO;
import br.com.fiap.laudoapi.core.dto.regra.RegraDTO;
import br.com.fiap.laudoapi.core.dto.regra.VersaoRegrasDTO;
import br.com.fiap.laudoapi.core.usecase.regra.listar.ListarRegrasUseCase;
import br.com.fiap.laudoapi.core.usecase.regra.versionar.CriarVersaoRegrasUseCase;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
public class RegraController {

    private final ListarRegrasUseCase listarRegrasUseCase;
    private final CriarVersaoRegrasUseCase criarVersaoRegrasUseCase;

    public List<RegraDTO> listarRegras(LocalDate data) {
        return listarRegrasUseCase.executar(data);
    }

    public VersaoRegrasDTO salvarVersaoRegras(LocalDate vigenteDesde, List<AlteracaoRegraDTO> alteracoes) {
        return criarVersaoRegrasUseCase.executar(vigenteDesde, alteracoes);
    }
}
package br.com.fiap.laudoapi.core.controller.regra;

import br.com.fiap.laudoapi.core.dto.regra.RegraDTO;
import br.com.fiap.laudoapi.core.usecase.regra.listar.ListarRegrasUseCase;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
public class RegraController {

    private final ListarRegrasUseCase listarRegrasUseCase;

    public List<RegraDTO> listarRegras(LocalDate data) {
        return listarRegrasUseCase.executar(data);
    }
}
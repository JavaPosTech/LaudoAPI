package br.com.fiap.laudoapi.core.controller.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.dto.PaginaDTO;
import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoDTO;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoRecebidoDTO;
import br.com.fiap.laudoapi.core.usecase.laudo.buscar.BuscarLaudoUseCase;
import br.com.fiap.laudoapi.core.usecase.laudo.listar.ListarLaudosUseCase;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class LaudoController {

    private final BuscarLaudoUseCase buscarLaudoUseCase;
    private final SalvarLaudoUseCase salvarLaudoUseCase;
    private final ListarLaudosUseCase listarLaudosUseCase;

    public PaginaDTO<LaudoDTO> listarLaudos(FiltroLaudos filtro, int pagina, int tamanho, UsuarioAutenticado usuario) {
        return listarLaudosUseCase.executar(filtro, pagina, tamanho, usuario);
    }

    public LaudoDTO buscarLaudo(UUID id, UsuarioAutenticado usuario) {
        return buscarLaudoUseCase.executar(id, usuario);
    }

    public LaudoRecebidoDTO salvarLaudo(Laudo laudo, UsuarioAutenticado usuario) {
        return salvarLaudoUseCase.executar(laudo, usuario);
    }
}
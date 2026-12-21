package br.com.fiap.laudoapi.core.usecase.laudo.listar;

import br.com.fiap.laudoapi.core.domain.acesso.EscopoLaudo;
import br.com.fiap.laudoapi.core.dto.PaginaDTO;
import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoDTO;
import br.com.fiap.laudoapi.core.gateway.laudo.LaudoGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ListarLaudosUseCase {

    private final LaudoGateway laudoGateway;

    public PaginaDTO<LaudoDTO> executar(FiltroLaudos filtro, int pagina, int tamanho, UsuarioAutenticado usuario) {
        validarPaginacao(pagina, tamanho);
        validarPeriodo(filtro);

        return laudoGateway.listar(EscopoLaudo.restringir(filtro, usuario), pagina, tamanho).map(LaudoDTO::de);
    }

    private void validarPaginacao(int pagina, int tamanho) {
        if (pagina < 0) {
            throw new IllegalArgumentException("A página deve começar em 0!");
        }

        if (tamanho < 1 || tamanho > 100) {
            throw new IllegalArgumentException("O tamanho da página deve ficar entre 1 e 100!");
        }
    }

    private void validarPeriodo(FiltroLaudos filtro) {
        if (filtro.dataInicio() != null && filtro.dataFim() != null && filtro.dataInicio().isAfter(filtro.dataFim())) {
            throw new IllegalArgumentException("A data de início não pode ser depois da data de fim!");
        }
    }
}
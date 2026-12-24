package br.com.fiap.laudoapi.core.domain.acesso;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;
import br.com.fiap.laudoapi.core.enums.Papel;
import br.com.fiap.laudoapi.core.exceptions.AcessoNegadoException;

public class EscopoLaudo {

    private EscopoLaudo() {}

    public static void validarEnvio(Laudo laudo, UsuarioAutenticado usuario) {
        if (usuario.papel() != Papel.LABORATORIO) {
            throw new AcessoNegadoException("Só um laboratório pode enviar laudos!");
        }

        if (!laudo.getLaboratorioCnes().equals(usuario.cnes())) {
            throw new AcessoNegadoException("O laboratório só pode enviar laudos com o próprio CNES!");
        }
    }

    public static void validarConsulta(Laudo laudo, UsuarioAutenticado usuario) {
        var permitido = switch (usuario.papel()) {
            case LABORATORIO -> laudo.getLaboratorioCnes().equals(usuario.cnes());
            case PROFISSIONAL_UBS -> laudo.getPaciente().unidadeReferenciaCnes().equals(usuario.cnes());
            case NAVEGADOR -> laudo.getPaciente().municipioIbge().equals(usuario.municipioIbge());
            case GESTOR -> false;
        };

        if (!permitido) {
            throw new AcessoNegadoException("Este laudo está fora da unidade ou do município do seu acesso!");
        }
    }

    public static FiltroLaudos restringir(FiltroLaudos filtro, UsuarioAutenticado usuario) {
        return switch (usuario.papel()) {
            case LABORATORIO -> new FiltroLaudos(filtro.unidadeReferenciaCnes(), filtro.municipioIbge(), exigir(usuario.cnes(), "cnes"), filtro.situacao(), filtro.classificacao(), filtro.dataInicio(), filtro.dataFim());
            case PROFISSIONAL_UBS -> new FiltroLaudos(exigir(usuario.cnes(), "cnes"), filtro.municipioIbge(), filtro.laboratorioCnes(), filtro.situacao(), filtro.classificacao(), filtro.dataInicio(), filtro.dataFim());
            case NAVEGADOR -> new FiltroLaudos(filtro.unidadeReferenciaCnes(), exigir(usuario.municipioIbge(), "municipioIbge"), filtro.laboratorioCnes(), filtro.situacao(), filtro.classificacao(), filtro.dataInicio(), filtro.dataFim());
            case GESTOR -> throw new AcessoNegadoException("O gestor não consulta laudos individuais!");
        };
    }

    private static String exigir(String valor, String claim) {
        if (valor == null || valor.isBlank()) {
            throw new AcessoNegadoException("O token não traz o claim " + claim + ", obrigatório para este papel!");
        }

        return valor;
    }
}
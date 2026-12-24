package br.com.fiap.laudoapi.infra.adapter.mapper.usuario;

import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.enums.Papel;
import br.com.fiap.laudoapi.core.exceptions.AcessoNegadoException;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Arrays;

public class UsuarioAutenticadoMapper {

    private UsuarioAutenticadoMapper() {}

    public static UsuarioAutenticado toUsuario(Jwt jwt) {
        return new UsuarioAutenticado(
                jwt.getSubject(),
                papel(jwt.getClaimAsString("papel")),
                jwt.getClaimAsString("cnes"),
                jwt.getClaimAsString("municipioIbge")
        );
    }

    private static Papel papel(String papel) {
        return Arrays.stream(Papel.values())
                .filter(valor -> valor.name().equals(papel))
                .findFirst()
                .orElseThrow(() -> new AcessoNegadoException("O papel do token não é reconhecido pela LaudoAPI!"));
    }
}
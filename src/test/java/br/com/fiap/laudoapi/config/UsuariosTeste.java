package br.com.fiap.laudoapi.config;

import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.enums.Papel;

public interface UsuariosTeste {

    UsuarioAutenticado LUCIA_GESTORA = new UsuarioAutenticado("lucia.gestora", Papel.GESTOR, null, "3550308");
    UsuarioAutenticado LAB_CENTRAL = new UsuarioAutenticado("lab.central", Papel.LABORATORIO, "0000002", "3550308");
    UsuarioAutenticado CARLOS_NAVEGADOR = new UsuarioAutenticado("carlos.navegador", Papel.NAVEGADOR, null, "3550308");
    UsuarioAutenticado ANA_ENFERMEIRA = new UsuarioAutenticado("ana.enfermeira", Papel.PROFISSIONAL_UBS, "0000001", "3550308");
    UsuarioAutenticado BRUNO_ENFERMEIRO = new UsuarioAutenticado("bruno.enfermeiro", Papel.PROFISSIONAL_UBS, "0000009", "3550308");
}
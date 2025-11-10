package com.kauan.paiva.clean_arch.application.usecases;

import com.kauan.paiva.clean_arch.application.gateways.RepositorioDeUsuario;
import com.kauan.paiva.clean_arch.domain.entities.usuario.Usuario;

public class CriarUsuario {

    private final RepositorioDeUsuario repositorioDeUsuario;

    public CriarUsuario(RepositorioDeUsuario repositorioDeUsuario) {
        this.repositorioDeUsuario = repositorioDeUsuario;
    }

    public Usuario cadastrarUsuario(Usuario usuario) {
        return repositorioDeUsuario.cadastrarUsuario(usuario);
    }
}

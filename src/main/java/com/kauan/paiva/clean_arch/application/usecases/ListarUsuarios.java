package com.kauan.paiva.clean_arch.application.usecases;

import com.kauan.paiva.clean_arch.application.gateways.RepositorioDeUsuario;
import com.kauan.paiva.clean_arch.domain.entities.usuario.Usuario;

import java.util.List;

public class ListarUsuarios {

    private final RepositorioDeUsuario repositorioDeUsuario;

    public ListarUsuarios(RepositorioDeUsuario repositorioDeUsuario) {
        this.repositorioDeUsuario = repositorioDeUsuario;
    }

    public List<Usuario> listarTodos(){
        return this.repositorioDeUsuario.listarTodos();
    }
}

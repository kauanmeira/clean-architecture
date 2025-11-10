package com.kauan.paiva.clean_arch.application.gateways;

import com.kauan.paiva.clean_arch.domain.entities.usuario.Usuario;

import java.util.List;

public interface RepositorioDeUsuario {

    Usuario cadastrarUsuario(Usuario usuario);

    List<Usuario> listarTodos();
}

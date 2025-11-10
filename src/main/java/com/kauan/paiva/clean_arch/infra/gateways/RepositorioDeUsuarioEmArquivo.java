package com.kauan.paiva.clean_arch.infra.gateways;

import com.kauan.paiva.clean_arch.application.gateways.RepositorioDeUsuario;
import com.kauan.paiva.clean_arch.domain.entities.usuario.Usuario;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RepositorioDeUsuarioEmArquivo implements RepositorioDeUsuario {

    private List<Usuario> usuarios = new ArrayList<>();

    @Override
    public Usuario cadastrarUsuario(Usuario usuario) {
        this.usuarios.add(usuario);
        return usuario;
    }

    @Override
    public List<Usuario> listarTodos() {
        return this.usuarios;
    }

    public void gravaEmArquivo(String nomeArquivo){
        FileWriter file = null;
        try {
            file = new FileWriter(nomeArquivo);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            file.write(this.usuarios.toString());
            file.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

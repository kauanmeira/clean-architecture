package com.kauan.paiva.clean_arch;

import com.kauan.paiva.clean_arch.domain.entities.usuario.Usuario;
import com.kauan.paiva.clean_arch.infra.gateways.RepositorioDeUsuarioEmArquivo;

import java.time.LocalDate;

public class UsuarioArquivos {

    public static void main(String[] args){
        RepositorioDeUsuarioEmArquivo repositorio = new RepositorioDeUsuarioEmArquivo();

        repositorio.cadastrarUsuario(new Usuario("461.495.928-80", "Kauan", LocalDate.of(2004, 10, 30), "kauan@gmail.com"));
        repositorio.cadastrarUsuario(new Usuario("461.495.928-80", "Kauan", LocalDate.of(2004, 10, 30), "kauan@gmail.com"));
        repositorio.cadastrarUsuario(new Usuario("461.495.928-80", "Kauan", LocalDate.of(2004, 10, 30), "kauan@gmail.com"));
        repositorio.cadastrarUsuario(new Usuario("461.495.928-80", "Kauan", LocalDate.of(2004, 10, 30), "kauan@gmail.com"));

        repositorio.gravaEmArquivo("usuarios.txt");
    }
}

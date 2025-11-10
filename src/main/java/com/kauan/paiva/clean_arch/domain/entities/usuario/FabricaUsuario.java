package com.kauan.paiva.clean_arch.domain.entities.usuario;

import com.kauan.paiva.clean_arch.domain.Endereco;

import java.time.LocalDate;

//Padrão Builder não confundir com Factory
public class FabricaUsuario {

    private Usuario usuario;

    public Usuario fabricarUsuarioComNomeCpfNascimento(String cpf, String nome, LocalDate nascimento) {
        this.usuario = new Usuario(cpf, nome, nascimento, "");
        return this.usuario;
    }

    public Usuario incluirEndereco(String cep, Integer numero, String complemento) {
        this.usuario.setEndereco(new Endereco(cep, numero, complemento));
        return this.usuario;
    }
}

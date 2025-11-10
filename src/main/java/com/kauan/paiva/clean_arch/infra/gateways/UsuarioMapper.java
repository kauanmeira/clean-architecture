package com.kauan.paiva.clean_arch.infra.gateways;

import com.kauan.paiva.clean_arch.domain.entities.usuario.Usuario;
import com.kauan.paiva.clean_arch.infra.controller.UsuarioDto;
import com.kauan.paiva.clean_arch.infra.persistence.UsuarioEntity;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioEntity toEntity(Usuario usuario) {
        return UsuarioEntity.builder()
                .cpf(usuario.getCpf())
                .nome(usuario.getNome())
                .nascimento(usuario.getNascimento())
                .email(usuario.getEmail())
                .build();
    }

    public Usuario toDomain(UsuarioEntity entity) {
        return Usuario.builder()
                .cpf(entity.getCpf())
                .nome(entity.getNome())
                .nascimento(entity.getNascimento())
                .email(entity.getEmail())
                .build();
    }

    public Usuario toDomain(UsuarioDto usuario) {
        return Usuario.builder()
                .cpf(usuario.cpf())
                .nome(usuario.nome())
                .nascimento(usuario.nascimento())
                .email(usuario.email())
                .build();
    }

    public UsuarioDto toDto(Usuario usuario) {
        return UsuarioDto.builder()
                .cpf(usuario.getCpf())
                .nome(usuario.getNome())
                .nascimento(usuario.getNascimento())
                .email(usuario.getEmail())
                .build();
    }
}

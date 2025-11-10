package com.kauan.paiva.clean_arch.infra.gateways;

import com.kauan.paiva.clean_arch.application.gateways.RepositorioDeUsuario;
import com.kauan.paiva.clean_arch.domain.entities.usuario.Usuario;
import com.kauan.paiva.clean_arch.infra.persistence.UsuarioEntity;
import com.kauan.paiva.clean_arch.infra.persistence.UsuarioRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RepositorioDeUsuarioJpa implements RepositorioDeUsuario {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    public RepositorioDeUsuarioJpa(UsuarioRepository usuarioRepository,
                                   UsuarioMapper usuarioMapper) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
    }

    @Override
    public Usuario cadastrarUsuario(Usuario usuario) {
        return usuarioMapper.toDomain(usuarioRepository.save(usuarioMapper.toEntity(usuario)));
    }

    @Override
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll().stream().map(usuarioMapper::toDomain).toList();
    }
}

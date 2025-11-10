package com.kauan.paiva.clean_arch.config;

import com.kauan.paiva.clean_arch.application.gateways.RepositorioDeUsuario;
import com.kauan.paiva.clean_arch.application.usecases.CriarUsuario;
import com.kauan.paiva.clean_arch.application.usecases.ListarUsuarios;
import com.kauan.paiva.clean_arch.infra.gateways.RepositorioDeUsuarioJpa;
import com.kauan.paiva.clean_arch.infra.gateways.UsuarioMapper;
import com.kauan.paiva.clean_arch.infra.persistence.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UsuarioConfig {

    @Bean
    CriarUsuario criarUsuario(RepositorioDeUsuario repositorioDeUsuario) {
        return new CriarUsuario(repositorioDeUsuario);
    }

    @Bean
    ListarUsuarios listarUsuarios(RepositorioDeUsuario repositorioDeUsuario) {
        return new ListarUsuarios(repositorioDeUsuario);
    }

    @Bean
    RepositorioDeUsuarioJpa repositorioDeUsuarioJpa(UsuarioRepository usuarioRepository, UsuarioMapper usuarioMapper) {
        return new RepositorioDeUsuarioJpa(usuarioRepository, usuarioMapper);
    }

    @Bean
    UsuarioMapper usuarioMapper() {
        return new UsuarioMapper();
    }
}

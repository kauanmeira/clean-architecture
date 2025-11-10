package com.kauan.paiva.clean_arch.infra.controller;

import com.kauan.paiva.clean_arch.application.usecases.CriarUsuario;
import com.kauan.paiva.clean_arch.application.usecases.ListarUsuarios;
import com.kauan.paiva.clean_arch.infra.gateways.UsuarioMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final CriarUsuario criarUsuario;
    private final ListarUsuarios listarUsuarios;
    private final UsuarioMapper usuarioMapper;

    public UsuarioController(CriarUsuario criarUsuario,
                             ListarUsuarios listarUsuarios,
                             UsuarioMapper usuarioMapper) {
        this.criarUsuario = criarUsuario;
        this.listarUsuarios = listarUsuarios;
        this.usuarioMapper = usuarioMapper;
    }

    @PostMapping
    public UsuarioDto cadastrarUsuario(@RequestBody UsuarioDto usuarioDto) {
        return usuarioMapper.toDto(criarUsuario.cadastrarUsuario(usuarioMapper.toDomain(usuarioDto)));
    }

    @GetMapping
    public List<UsuarioDto> listarTodos() {
        return listarUsuarios.listarTodos().stream().map(usuarioMapper::toDto).toList();
    }
}

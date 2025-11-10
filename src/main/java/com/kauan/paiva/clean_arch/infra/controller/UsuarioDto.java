package com.kauan.paiva.clean_arch.infra.controller;

import lombok.Builder;

import java.time.LocalDate;

@Builder
public record UsuarioDto(
        String cpf,
        String nome,
        LocalDate nascimento,
        String email
) {}

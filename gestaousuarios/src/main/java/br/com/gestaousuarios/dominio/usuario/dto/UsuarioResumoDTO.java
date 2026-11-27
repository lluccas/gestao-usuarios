package br.com.gestaousuarios.dominio.usuario.dto;

import java.util.UUID;

public record UsuarioResumoDTO(
        UUID id,
        String nome,
        String email
) {}


package br.com.gestaousuarios.dominio.usuario.dto;

import br.com.gestaousuarios.dominio.usuario.model.PerfilUsuario;

import java.time.LocalDateTime;
import java.util.UUID;

public record UsuarioResponseDTO(
        UUID id,
        String nome,
        String email,
        PerfilUsuario perfil,
        LocalDateTime dataCriacao
) {}

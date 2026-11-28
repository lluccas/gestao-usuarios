
package br.com.gestaousuarios.dominio.usuario.dto;

import br.com.gestaousuarios.dominio.usuario.model.PerfilUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioAtualizacaoDTO(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 150)
        String email,

        @Size(min = 8, max = 100,
                message = "A senha deve ter entre 8 e 100 caracteres.")
        String senha,

        PerfilUsuario perfil

) {
}

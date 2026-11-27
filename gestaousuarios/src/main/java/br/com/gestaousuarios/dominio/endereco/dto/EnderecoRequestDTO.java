package br.com.gestaousuarios.dominio.endereco.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EnderecoRequestDTO(

        @Size(max = 150)
        String logradouro,

        @NotBlank(message = "O número é obrigatório")
        @Size(max = 20)
        String numero,

        @Size(max = 100)
        String complemento,

        @Size(max = 100)
        String bairro,

        @Size(max = 100)
        String cidade,

        String estado,

        @NotBlank(message = "O CEP é obrigatório")
        @Size(min = 8, max = 9)
        String cep

) {}

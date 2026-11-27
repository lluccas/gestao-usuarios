package br.com.gestaousuarios.dominio.auth.dto;

public record LoginResponseDTO(

        String token,
        String tipo,
        long expiracao

) {}
package br.com.gestaousuarios.dominio.auth.service;

import br.com.gestaousuarios.infra.security.JwtProperties;
import br.com.gestaousuarios.infra.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Service;
import br.com.gestaousuarios.dominio.auth.dto.LoginRequestDTO;
import br.com.gestaousuarios.dominio.auth.dto.LoginResponseDTO;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            JwtProperties jwtProperties
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    public LoginResponseDTO autenticar(LoginRequestDTO dados) {
        /*
        UsernamePasswordAuthenticationToken: recebe o e-mail e a senha informados.
        authenticationManager.authenticate(): solicita ao Spring Security a validação das credenciais.
        authentication.getName(): recupera o e-mail do usuário autenticado.
        jwtService.gerarToken(): gera o JWT.
        LoginResponseDTO: devolve o token, o tipo e o tempo de expiração.
        */
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        dados.email(),
                        dados.senha()
                )
        );

        /*
        getAuthorities() recupera as permissões do usuário autenticado.
        findFirst() pega a autoridade encontrada.
        getAuthority() recupera, por exemplo, ROLE_ADMIN.
        replace("ROLE_", "") transforma em ADMIN.
        O perfil é enviado junto com o e-mail para gerar o JWT.
        */
        String perfil = authentication.getAuthorities()
                .stream()
                .findFirst()
                .orElseThrow()
                .getAuthority()
                .replace("ROLE_", "");

        String token = jwtService.gerarToken(
                authentication.getName(),
                perfil
        );

        return new LoginResponseDTO(
                token,
                "Bearer",
                jwtProperties.getExpiration()
        );
    }
}
package br.com.gestaousuarios.infra.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.AuthenticationException;

/*
Ler o cabeçalho Authorization.
Identificar o token Bearer.
Validar o JWT.
Recuperar o usuário correspondente.
Registrar a autenticação no contexto do Spring Security.
*/
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioDetailsService usuarioDetailsService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UsuarioDetailsService usuarioDetailsService
    ) {
        this.jwtService = jwtService;
        this.usuarioDetailsService = usuarioDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        /*
        Authorization: é o cabeçalho HTTP onde o cliente envia as credenciais.
        Bearer: é o padrão utilizado para enviar o token JWT.
        startsWith("Bearer "): verifica se o cabeçalho começa com esse padrão.
        return: encerra a execução do nosso filtro, deixando a requisição seguir sem autenticação JWT.
        */
        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);
        /*
        validarToken(token) verifica se o JWT é válido, incluindo sua assinatura e expiração.
        ! significa negação: executa o bloco quando o token não é válido.
        Se for inválido, a requisição continua sem autenticação. As regras do Spring Security decidirão se ela pode acessar o endpoint.
        */
        if (!jwtService.validarToken(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        /*
        O filtro extrai o e-mail do JWT.
        O UsuarioDetailsService consulta o banco de dados.
        Se encontrar o usuário, retorna os dados reconhecidos pelo Spring Security.
        Se não encontrar, lança UsernameNotFoundException.
        */
        String email = jwtService.extrairEmail(token);


        /*
        Se o usuário existir, o filtro continua normalmente.
        Se o usuário tiver sido excluído, limpamos o contexto de segurança.
        A requisição segue sem autenticação.
        O Spring Security aplica suas regras e bloqueia o acesso protegido.
        */
        UserDetails userDetails;

        try {
            userDetails = usuarioDetailsService.loadUserByUsername(email);
        } catch (UsernameNotFoundException ex) {
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        }

        /*
        userDetails: representa o usuário que encontramos no banco.
        null: não precisamos armazenar a senha na autenticação.
        userDetails.getAuthorities(): informa as permissões do usuário, como ROLE_USER ou ROLE_ADMIN.
        */
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        authentication.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request)
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);


        filterChain.doFilter(request, response);
    }
}
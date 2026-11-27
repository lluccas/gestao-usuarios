package br.com.gestaousuarios.infra.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    /*
    @Service: registra o serviço no Spring.
    JwtProperties: fornece a chave secreta e o tempo de validade.
    SecretKey: representa a chave criptográfica utilizada na assinatura.
    Keys.hmacShaKeyFor(): transforma a chave em um objeto compatível com o algoritmo HMAC.
    */
    private final JwtProperties jwtProperties;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    private SecretKey obterChave() {
        return Keys.hmacShaKeyFor(
                jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8)
        );
    }

    public String gerarToken(String email, String perfil) {

        Date agora = new Date();

        Date expiracao = new Date(
                agora.getTime() + jwtProperties.getExpiration()
        );

        return Jwts.builder()
                .subject(email)
                .claim("perfil", perfil)
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(obterChave())
                .compact();
    }

    public String extrairEmail(String token) {
        /*
        Jwts.parser(): inicia o leitor do token.
        verifyWith(obterChave()): informa a chave usada para verificar a assinatura.
        build(): constrói o parser.
        parseSignedClaims(token): valida e interpreta o JWT.
        getPayload(): acessa os dados do token.
        getSubject(): recupera o e-mail que colocamos durante a geração.
        */
        return Jwts.parser()
                .verifyWith(obterChave())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean validarToken(String token) {
        /*
        try: tenta interpretar e validar o token.
        extrairEmail(token): verifica assinatura, integridade e validade temporal.
        return true: se tudo estiver correto, o token é válido.
        catch: captura erros, como token expirado, adulterado ou malformado.
        return false: informa que o token não é válido.
        */
        try {
            extrairEmail(token);
            return true;

        } catch (Exception exception) {
            return false;
        }
    }

}
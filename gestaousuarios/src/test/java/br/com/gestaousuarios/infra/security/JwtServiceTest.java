
package br.com.gestaousuarios.infra.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.test.util.ReflectionTestUtils;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        /*
        ReflectionTestUtils: permite configurar campos privados durante os testes.
        secret: fornece uma chave com tamanho suficiente para o algoritmo HS256.
        expiration: define uma validade de uma hora.
        @BeforeEach: executa essa preparação antes de cada teste.
        */
        JwtProperties properties = new JwtProperties();

        ReflectionTestUtils.setField(
                properties,
                "secret",
                "chave-secreta-exclusiva-para-testes-jwt-com-mais-de-32-bytes"
        );

        ReflectionTestUtils.setField(
                properties,
                "expiration",
                3600000L
        );

        jwtService = new JwtService(properties);
    }

    @Test
    void deveGerarTokenComSucesso() {
        /*
        assertNotNull: o token foi gerado.
        assertFalse: o token não está vazio.
        split("\\."): verifica se o JWT possui as três partes separadas por pontos:
        - Header
        - Payload
        - Signature
        */
        String email = "usuario@teste.com";

        String token = jwtService.gerarToken(email, "USER");

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void deveExtrairEmailDoTokenComSucesso() {
        /*
        Geramos um token contendo o e-mail.
        Extraímos o e-mail desse token.
        Comparamos o resultado com o valor original.
        */
        String email = "usuario@teste.com";

        String token = jwtService.gerarToken(email, "USER");

        String emailExtraido = jwtService.extrairEmail(token);

        assertEquals(email, emailExtraido);
    }

    @Test
    void deveValidarTokenComSucesso() {
        /*
        Geramos um token válido.
        Chamamos validarToken().
        Verificamos se o resultado é true.
        */
        String token = jwtService.gerarToken(
                "usuario@teste.com",
                "USER"
        );

        boolean resultado = jwtService.validarToken(token);

        assertTrue(resultado);
    }

    @Test
    void naoDeveValidarTokenInvalido() {
        /*
        Enviamos uma String que não representa um JWT válido.
        O método validarToken() tenta interpretar o conteúdo.
        O parser lança uma exceção.
        Nosso catch captura o erro e retorna false.
        */
        String tokenInvalido = "token.invalido.assinatura";

        boolean resultado = jwtService.validarToken(tokenInvalido);

        assertFalse(resultado);
    }

    @Test
    void naoDeveValidarTokenAdulterado() {
        /*
        Geramos um token legítimo.
        Alteramos parte da assinatura.
        Tentamos validar o token adulterado.
        Esperamos false.
        */
        String token = jwtService.gerarToken(
                "usuario@teste.com",
                "USER"
        );

        String tokenAdulterado = token.substring(0, token.length() - 5) + "12345";

        boolean resultado = jwtService.validarToken(tokenAdulterado);

        assertFalse(resultado);
    }

    @Test
    void naoDeveValidarTokenExpirado() {
        /*
        Criamos uma configuração com validade de -1 segundo.
        Geramos um token que já nasce expirado.
        Tentamos validá-lo.
        Esperamos false.
        */
        JwtProperties properties = new JwtProperties();

        ReflectionTestUtils.setField(
                properties,
                "secret",
                "chave-secreta-exclusiva-para-testes-jwt-com-mais-de-32-bytes"
        );

        ReflectionTestUtils.setField(
                properties,
                "expiration",
                -1000L
        );

        JwtService jwtServiceExpirado = new JwtService(properties);

        String token = jwtServiceExpirado.gerarToken(
                "usuario@teste.com",
                "USER"
        );

        assertFalse(jwtServiceExpirado.validarToken(token));
    }
}

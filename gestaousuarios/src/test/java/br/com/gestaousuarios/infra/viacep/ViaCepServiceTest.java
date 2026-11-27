package br.com.gestaousuarios.infra.viacep;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
@ExtendWith(MockitoExtension.class): habilita o Mockito nos testes.
@Mock: cria uma simulação do cliente que consulta o ViaCEP.
@InjectMocks: cria o service e injeta nele o cliente simulado.
*/
@ExtendWith(MockitoExtension.class)
class ViaCepServiceTest {

    @Mock
    private ViaCepClient viaCepClient;

    @InjectMocks
    private ViaCepService viaCepService;

    @Test
    void deveConsultarCepComSucesso() {
        /*
        Criamos uma resposta simulada do ViaCEP.
            Configuramos o Mockito para devolver essa resposta quando receber o CEP sem pontuação.
            Chamamos o service passando 01001-000.
            Verificamos se ele normalizou o CEP para 01001000.
            Conferimos se a resposta contém a cidade e o estado esperados.
            */
        ViaCepResponseDTO resposta = new ViaCepResponseDTO(
                "01001000",
                "Praça da Sé",
                "",
                "Sé",
                "São Paulo",
                "SP",
                false
        );

        when(viaCepClient.consultarCep("01001000"))
                .thenReturn(resposta);

        ViaCepResponseDTO resultado =
                viaCepService.consultarCep("01001-000");

        assertNotNull(resultado);
        assertEquals("São Paulo", resultado.localidade());
        assertEquals("SP", resultado.uf());

        verify(viaCepClient).consultarCep("01001000");
    }

    @Test
    void deveLancarExcecaoQuandoCepForInvalido() {
        /*
        assertThrows: confirma que o service lançou uma exceção.
        BAD_REQUEST: verifica se o erro corresponde ao HTTP 400.
        verifyNoInteractions: garante que o cliente ViaCEP não foi chamado.
        */
        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> viaCepService.consultarCep("12345")
        );

        assertEquals(HttpStatus.BAD_REQUEST, excecao.getStatusCode());

        verifyNoInteractions(viaCepClient);
    }

    @Test
    void deveLancarExcecaoQuandoCepNaoForEncontrado() {
        /*
        400 Bad Request: o CEP enviado é inválido.
        404 Not Found: o CEP tem formato válido, mas não foi encontrado.
        */
        ViaCepResponseDTO resposta = new ViaCepResponseDTO(
                "99999999",
                "",
                "",
                "",
                "",
                "",
                true
        );

        when(viaCepClient.consultarCep("99999999"))
                .thenReturn(resposta);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> viaCepService.consultarCep("99999999")
        );

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());

        verify(viaCepClient).consultarCep("99999999");
    }

    @Test
    void deveLancarExcecaoQuandoRespostaDoViaCepForNula() {
        /*
        thenReturn(null): simula uma resposta vazia do cliente.
        assertThrows: confirma que o service não aceita a resposta nula.
        NOT_FOUND: verifica o HTTP 404.
        verify: confirma que a consulta foi realizada.
        */
        when(viaCepClient.consultarCep("01001000"))
                .thenReturn(null);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> viaCepService.consultarCep("01001000")
        );

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());

        verify(viaCepClient).consultarCep("01001000");
    }

    @Test
    void deveRemoverCaracteresEspeciaisDoCep() {

        ViaCepResponseDTO resposta = new ViaCepResponseDTO(
                "01001000",
                "Praça da Sé",
                "",
                "Sé",
                "São Paulo",
                "SP",
                false
        );

        when(viaCepClient.consultarCep("01001000"))
                .thenReturn(resposta);

        viaCepService.consultarCep("01001-000");

        verify(viaCepClient).consultarCep("01001000");
    }

}
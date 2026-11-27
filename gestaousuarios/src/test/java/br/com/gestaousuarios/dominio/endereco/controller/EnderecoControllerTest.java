package br.com.gestaousuarios.dominio.endereco.controller;

import br.com.gestaousuarios.dominio.endereco.service.EnderecoService;

import br.com.gestaousuarios.infra.security.JwtService;
import br.com.gestaousuarios.infra.security.UsuarioDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.mockito.Mockito.*;
import br.com.gestaousuarios.dominio.endereco.dto.EnderecoRequestDTO;
import br.com.gestaousuarios.dominio.endereco.dto.EnderecoResponseDTO;

import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


/*
@WebMvcTest: carrega o Controller para os testes.
MockMvc: simula requisições HTTP.
@MockitoBean: simula o EnderecoService.
addFilters = false: desativa os filtros de segurança somente nesses testes.
*/
@WebMvcTest(EnderecoController.class)
@AutoConfigureMockMvc(addFilters = false)
class EnderecoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnderecoService enderecoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioDetailsService usuarioDetailsService;

    @Test
    void deveCadastrarEnderecoComSucesso() throws Exception {
        /*
        201: o endpoint informa que o endereço foi criado.
        jsonPath: verifica os campos retornados pela API.
        when: simula a resposta do service.
        verify: confirma que o controller chamou o service.
        */
        UUID usuarioId = UUID.randomUUID();

        EnderecoResponseDTO resposta = new EnderecoResponseDTO(
                UUID.randomUUID(),
                "Praça da Sé",
                "123",
                "Apartamento 10",
                "Sé",
                "São Paulo",
                "SP",
                "01001-000"
        );

        when(enderecoService.cadastrar(
                eq(usuarioId),
                any(EnderecoRequestDTO.class)
        )).thenReturn(resposta);

        mockMvc.perform(post("/api/usuarios/{usuarioId}/enderecos", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "numero": "123",
                                "complemento": "Apartamento 10",
                                "cep": "01001000"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.logradouro").value("Praça da Sé"))
                .andExpect(jsonPath("$.numero").value("123"))
                .andExpect(jsonPath("$.cidade").value("São Paulo"))
                .andExpect(jsonPath("$.cep").value("01001-000"));

        verify(enderecoService).cadastrar(
                eq(usuarioId),
                any(EnderecoRequestDTO.class)
        );
    }

    @Test
    void deveRetornarErroQuandoDadosDoEnderecoForemInvalidos() throws Exception {
        /*
        "numero": "" viola o @NotBlank.
        "cep": "0100" viola o tamanho mínimo definido no DTO.
        isBadRequest() verifica se a API respondeu com HTTP 400.
        never() confirma que o service não foi chamado.
        */
        UUID usuarioId = UUID.randomUUID();

        mockMvc.perform(post("/api/usuarios/{usuarioId}/enderecos", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "numero": "",
                                "cep": "0100"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(enderecoService, never()).cadastrar(
                eq(usuarioId),
                any(EnderecoRequestDTO.class)
        );
    }

    @Test
    void deveListarEnderecosPorUsuarioComSucesso() throws Exception {
        /*
        isOk(): a API retorna HTTP 200.
        $[0]: acessa o primeiro elemento da lista JSON.
        List.of(endereco): simula uma lista contendo um endereço.
        verify: confirma que o controller solicitou a listagem ao service.
        */
        UUID usuarioId = UUID.randomUUID();

        EnderecoResponseDTO endereco = new EnderecoResponseDTO(
                UUID.randomUUID(),
                "Praça da Sé",
                "123",
                "Apartamento 10",
                "Sé",
                "São Paulo",
                "SP",
                "01001-000"
        );

        when(enderecoService.listarPorUsuario(usuarioId))
                .thenReturn(List.of(endereco));

        mockMvc.perform(get("/api/usuarios/{usuarioId}/enderecos", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].logradouro").value("Praça da Sé"))
                .andExpect(jsonPath("$[0].numero").value("123"))
                .andExpect(jsonPath("$[0].cidade").value("São Paulo"));

        verify(enderecoService).listarPorUsuario(usuarioId);
    }

    @Test
    void deveBuscarEnderecoPorIdComSucesso() throws Exception {
        /*
        HTTP 200 OK: endereço encontrado.
        $.id: confirma se o ID retornado corresponde ao solicitado.
        jsonPath: valida os dados do endereço.
        verify: confirma que o controller chamou o méetodo correto do service.
        */
        UUID enderecoId = UUID.randomUUID();

        EnderecoResponseDTO resposta = new EnderecoResponseDTO(
                enderecoId,
                "Rua das Flores",
                "250",
                "Casa",
                "Centro",
                "São Paulo",
                "SP",
                "01001-000"
        );

        when(enderecoService.buscarPorId(enderecoId))
                .thenReturn(resposta);

        mockMvc.perform(get("/api/enderecos/{id}", enderecoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(enderecoId.toString()))
                .andExpect(jsonPath("$.logradouro").value("Rua das Flores"))
                .andExpect(jsonPath("$.numero").value("250"))
                .andExpect(jsonPath("$.cidade").value("São Paulo"));

        verify(enderecoService).buscarPorId(enderecoId);
    }

    @Test
    void deveAtualizarEnderecoComSucesso() throws Exception {
        /*
        HTTP 200 OK: atualização realizada.
        put(): simula uma requisição HTTP PUT.
        when(): simula o retorno do service.
        verify(): confirma que o controller encaminhou o ID e os dados ao service.
        */
        UUID enderecoId = UUID.randomUUID();

        EnderecoResponseDTO resposta = new EnderecoResponseDTO(
                enderecoId,
                "Avenida Paulista",
                "1000",
                "Apartamento 15",
                "Bela Vista",
                "São Paulo",
                "SP",
                "01310-100"
        );

        when(enderecoService.atualizar(
                eq(enderecoId),
                any(EnderecoRequestDTO.class)
        )).thenReturn(resposta);

        mockMvc.perform(put("/api/enderecos/{id}", enderecoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "numero": "1000",
                                "complemento": "Apartamento 15",
                                "cep": "01310100"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logradouro").value("Avenida Paulista"))
                .andExpect(jsonPath("$.numero").value("1000"))
                .andExpect(jsonPath("$.cidade").value("São Paulo"));

        verify(enderecoService).atualizar(
                eq(enderecoId),
                any(EnderecoRequestDTO.class)
        );
    }

    @Test
    void deveExcluirEnderecoComSucesso() throws Exception {
        /*
        delete(): simula uma requisição HTTP DELETE.
        204 No Content: confirma que a exclusão foi realizada sem retornar conteúdo.
        verify(): confirma que o controller chamou o metodo excluir() do service.
        */
        UUID enderecoId = UUID.randomUUID();

        mockMvc.perform(delete("/api/enderecos/{id}", enderecoId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(enderecoService).excluir(enderecoId);
    }
}
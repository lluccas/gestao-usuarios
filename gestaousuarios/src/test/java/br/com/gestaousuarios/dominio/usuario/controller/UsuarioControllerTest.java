
package br.com.gestaousuarios.dominio.usuario.controller;

import br.com.gestaousuarios.dominio.usuario.service.UsuarioService;
import br.com.gestaousuarios.dominio.usuario.model.PerfilUsuario;
import br.com.gestaousuarios.infra.security.JwtService;
import br.com.gestaousuarios.infra.security.UsuarioDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import br.com.gestaousuarios.dominio.usuario.dto.UsuarioRequestDTO;
import br.com.gestaousuarios.dominio.usuario.dto.UsuarioResponseDTO;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.mockito.ArgumentMatchers.any;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import br.com.gestaousuarios.dominio.usuario.dto.UsuarioAtualizacaoDTO;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioDetailsService usuarioDetailsService;

    @Test
    void deveCadastrarUsuarioComSucesso() throws Exception {
        /*
        post(): simula uma requisição HTTP POST.
        contentType(): informa que estamos enviando JSON.
        content(): representa o corpo da requisição.
        isCreated(): verifica se o Controller respondeu com HTTP 201.
        jsonPath(): verifica os campos do JSON retornado.
        doesNotExist(): garante que a senha não aparece na resposta.
        */
        // Arrange
        UsuarioRequestDTO dados = new UsuarioRequestDTO(
                "Luccas",
                "luccas@email.com",
                "12345678"
        );

        UsuarioResponseDTO resposta = new UsuarioResponseDTO(
                UUID.randomUUID(),
                "Luccas",
                "luccas@email.com",
                PerfilUsuario.USER,
                null
        );

        when(usuarioService.cadastrar(dados)).thenReturn(resposta);

        // Act e Assert
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "Luccas",
                                "email": "luccas@email.com",
                                "senha": "12345678"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Luccas"))
                .andExpect(jsonPath("$.email").value("luccas@email.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());

    }

    @Test
    void deveRetornarErroQuandoDadosDoCadastroForemInvalidos() throws Exception {
        /*
        Enviamos um nome vazio.
        Enviamos um e-mail inválido.
        Enviamos uma senha menor que o tamanho mínimo.
        O @Valid identifica os erros.
        A API retorna HTTP 400 Bad Request.
        O UsuarioService não é executado.
        */
        // Act e Assert
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "",
                                "email": "email-invalido",
                                "senha": "123"
                            }
                            """))
                .andExpect(status().isBadRequest());

        // Garante que o serviço não foi chamado
        verify(usuarioService, never()).cadastrar(any(UsuarioRequestDTO.class));
    }

    @Test
    void deveBuscarUsuarioPorIdComSucesso() throws Exception {
        /*
        get(): simula uma requisição HTTP GET.
        isOk(): verifica se a API retorna HTTP 200.
        jsonPath(): verifica se os dados retornados estão corretos.
        verify(): confirma que o Controller chamou o serviço com o ID correto.
        */
        // Arrange
        UUID id = UUID.randomUUID();

        UsuarioResponseDTO resposta = new UsuarioResponseDTO(
                id,
                "Luccas",
                "luccas@email.com",
                PerfilUsuario.USER,
                null
        );

        when(usuarioService.buscarPorId(id)).thenReturn(resposta);

        // Act e Assert
        mockMvc.perform(get("/api/usuarios/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nome").value("Luccas"))
                .andExpect(jsonPath("$.email").value("luccas@email.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        verify(usuarioService).buscarPorId(id);
    }

    @Test
    void deveListarUsuariosComPaginacao() throws Exception {
        /*
        A API aceita os parâmetros de paginação.
        O Controller repassa o Pageable para o serviço.
        A resposta contém os usuários e os metadados da página.
        O status HTTP retornado é 200 OK.
        */
        // Arrange
        UsuarioResponseDTO usuario = new UsuarioResponseDTO(
                UUID.randomUUID(),
                "Luccas",
                "luccas@email.com",
                PerfilUsuario.USER,
                null
        );

        Page<UsuarioResponseDTO> pagina = new PageImpl<>(
                List.of(usuario),
                PageRequest.of(0, 5),
                1
        );

        when(usuarioService.listar(any(), eq(null))).thenReturn(pagina);

        // Act e Assert
        mockMvc.perform(get("/api/usuarios")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sort", "nome,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Luccas"))
                .andExpect(jsonPath("$.content[0].email").value("luccas@email.com"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.size").value(5));

        verify(usuarioService).listar(any(), eq(null));
    }

    @Test
    void deveAtualizarUsuarioComSucesso() throws Exception {
        /*
        A requisição HTTP PUT chega ao Controller.
        O ID é recebido corretamente.
        O JSON é convertido em UsuarioAtualizacaoDTO.
        O serviço é chamado com os dados recebidos.
        A API retorna 200 OK com os dados atualizados.
        */
        // Arrange
        UUID id = UUID.randomUUID();

        UsuarioResponseDTO resposta = new UsuarioResponseDTO(
                id,
                "Luccas Torres",
                "luccas.novo@email.com",
                PerfilUsuario.USER,
                null
        );

        when(usuarioService.atualizar(
                eq(id),
                any(UsuarioAtualizacaoDTO.class)
        )).thenReturn(resposta);

        // Act e Assert
        mockMvc.perform(put("/api/usuarios/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "Luccas Torres",
                                "email": "luccas.novo@email.com",
                                "senha": "novaSenha123"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nome").value("Luccas Torres"))
                .andExpect(jsonPath("$.email").value("luccas.novo@email.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        verify(usuarioService).atualizar(
                eq(id),
                any(UsuarioAtualizacaoDTO.class)
        );
    }

    @Test
    void deveExcluirUsuarioComSucesso() throws Exception {
        /*
        delete(): simula uma requisição HTTP DELETE.
        isNoContent(): verifica o retorno 204 NO CONTENT.
        content().string(""): garante que a resposta não possui corpo.
        verify(): confirma que o serviço recebeu o ID correto.
        */
        // Arrange
        UUID id = UUID.randomUUID();

        doNothing().when(usuarioService).excluir(id);

        // Act e Assert
        mockMvc.perform(delete("/api/usuarios/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(usuarioService).excluir(id);
    }
}

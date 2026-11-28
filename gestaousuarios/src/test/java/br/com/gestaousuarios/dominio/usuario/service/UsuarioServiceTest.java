
package br.com.gestaousuarios.dominio.usuario.service;

import br.com.gestaousuarios.dominio.usuario.dto.UsuarioAtualizacaoDTO;
import br.com.gestaousuarios.dominio.usuario.dto.UsuarioRequestDTO;
import br.com.gestaousuarios.dominio.usuario.dto.UsuarioResponseDTO;
import br.com.gestaousuarios.dominio.usuario.mapper.UsuarioMapper;
import br.com.gestaousuarios.dominio.usuario.model.PerfilUsuario;
import br.com.gestaousuarios.dominio.usuario.model.UsuarioEntity;
import br.com.gestaousuarios.dominio.usuario.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import br.com.gestaousuarios.dominio.usuario.dto.MeuPerfilAtualizacaoDTO;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private UsuarioMapper usuarioMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @BeforeEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveCadastrarUsuarioComSucesso() {

        // Arrange - Preparação

        UsuarioRequestDTO dados = new UsuarioRequestDTO(
                "Luccas",
                "luccas@email.com",
                "12345678"
        );

        UsuarioEntity usuarioSalvo = new UsuarioEntity();
        usuarioSalvo.setNome("Luccas");
        usuarioSalvo.setEmail("luccas@email.com");
        usuarioSalvo.setSenha("senha-criptografada");

        when(usuarioRepository.existsByEmail("luccas@email.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("12345678"))
                .thenReturn("senha-criptografada");

        when(usuarioRepository.save(any(UsuarioEntity.class)))
                .thenReturn(usuarioSalvo);

        when(usuarioMapper.toResponseDTO(usuarioSalvo))
                .thenReturn(new UsuarioResponseDTO(
                        null,
                        "Luccas",
                        "luccas@email.com",
                        PerfilUsuario.USER,
                        null
                ));

        // Act - Execução

        UsuarioResponseDTO resposta = usuarioService.cadastrar(dados);

        // Assert - Verificação

        assertNotNull(resposta);
        assertEquals("Luccas", resposta.nome());
        assertEquals("luccas@email.com", resposta.email());

        verify(usuarioRepository).existsByEmail("luccas@email.com");
        verify(passwordEncoder).encode("12345678");
        verify(usuarioRepository).save(any(UsuarioEntity.class));
        verify(usuarioMapper).toResponseDTO(usuarioSalvo);
    }

    @Test
    void deveImpedirCadastroComEmailDuplicado() {

        // Arrange - Preparação

        UsuarioRequestDTO dados = new UsuarioRequestDTO(
                "Luccas",
                "luccas@email.com",
                "12345678"
        );

        when(usuarioRepository.existsByEmail("luccas@email.com"))
                .thenReturn(true);

        // Act + Assert - Execução e verificação

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.cadastrar(dados)
        );

        // Verifica o status HTTP

        assertEquals(HttpStatus.CONFLICT, excecao.getStatusCode());

        // Verifica se não tentou salvar o usuário

        verify(usuarioRepository, never()).save(any(UsuarioEntity.class));

        // Verifica se não tentou criptografar a senha

        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void deveSalvarSenhaCriptografada() {

        // Arrange

        UsuarioRequestDTO dados = new UsuarioRequestDTO(
                "Maria",
                "maria@email.com",
                "senha123456"
        );

        when(usuarioRepository.existsByEmail("maria@email.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("senha123456"))
                .thenReturn("senha-criptografada");

        // Act

        usuarioService.cadastrar(dados);

        // Assert

        verify(usuarioRepository).save(argThat(usuario ->
                usuario.getSenha().equals("senha-criptografada")
        ));
    }

    @Test
    void deveBuscarUsuarioPorIdComSucesso() {

        // Arrange

        UUID id = UUID.randomUUID();

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setNome("Luccas");
        usuario.setEmail("luccas@email.com");

        UsuarioResponseDTO respostaEsperada = new UsuarioResponseDTO(
                id,
                "Luccas",
                "luccas@email.com",
                PerfilUsuario.USER,
                null
        );

        when(usuarioRepository.findById(id))
                .thenReturn(Optional.of(usuario));

        when(usuarioMapper.toResponseDTO(usuario))
                .thenReturn(respostaEsperada);

        // Act

        UsuarioResponseDTO resposta = usuarioService.buscarPorId(id);

        // Assert

        assertNotNull(resposta);
        assertEquals(id, resposta.id());
        assertEquals("Luccas", resposta.nome());
        assertEquals("luccas@email.com", resposta.email());

        verify(usuarioRepository).findById(id);
        verify(usuarioMapper).toResponseDTO(usuario);
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoExistir() {

        // Arrange

        UUID id = UUID.randomUUID();

        when(usuarioRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act + Assert

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.buscarPorId(id)
        );

        // Verifica o status HTTP

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());

        // Verifica se consultou o repositório

        verify(usuarioRepository).findById(id);

        // Verifica se não tentou converter para DTO

        verify(usuarioMapper, never())
                .toResponseDTO(any(UsuarioEntity.class));
    }

    @Test
    void deveListarUsuariosComPaginacao() {
        /*
        Consulta o repositório utilizando o Pageable.
        Converte os usuários de UsuarioEntity para UsuarioResponseDTO.
        Retorna corretamente o resultado paginado.
        */
        // Arrange

        Pageable pageable = PageRequest.of(0, 5);

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setNome("Luccas");
        usuario.setEmail("luccas@email.com");

        UsuarioResponseDTO respostaEsperada = new UsuarioResponseDTO(
                null,
                "Luccas",
                "luccas@email.com",
                PerfilUsuario.USER,
                null
        );

        Page<UsuarioEntity> paginaUsuarios =
                new PageImpl<>(List.of(usuario), pageable, 1);

        when(usuarioRepository.findAll(pageable))
                .thenReturn(paginaUsuarios);

        when(usuarioMapper.toResponseDTO(usuario))
                .thenReturn(respostaEsperada);

        // Act

        Page<UsuarioResponseDTO> resposta =
                usuarioService.listar(pageable, null);

        /*
        List.of(usuario): lista com um usuário.
        pageable: configuração da página.
        1: total de registros existentes.
        */
        // Assert

        assertNotNull(resposta);
        assertEquals(1, resposta.getTotalElements());
        assertEquals(1, resposta.getContent().size());
        assertEquals("Luccas", resposta.getContent().get(0).nome());

        verify(usuarioRepository).findAll(pageable);
        verify(usuarioMapper).toResponseDTO(usuario);
    }

    @Test
    void deveAtualizarUsuarioComSucesso() {
        // Arrange
        /*
        O usuário é encontrado pelo ID.
        O sistema verifica se o novo e-mail já pertence a outra pessoa.
        A nova senha passa pelo PasswordEncoder.
        Os dados do usuário são atualizados.
        A resposta contém os dados atualizados.
        */
        UUID id = UUID.randomUUID();

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setNome("Luccas");
        usuario.setEmail("luccas@email.com");
        usuario.setSenha("senha-antiga");
        usuario.setPerfil(PerfilUsuario.USER);

        UsuarioEntity administrador = new UsuarioEntity();
        administrador.setNome("Administrador");
        administrador.setEmail("admin@email.com");
        administrador.setPerfil(PerfilUsuario.ADMIN);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@email.com",
                        null
                )
        );

        UsuarioAtualizacaoDTO dados = new UsuarioAtualizacaoDTO(
                "Luccas Torres",
                "luccas.novo@email.com",
                "novaSenha123",
                null
        );

        UsuarioResponseDTO respostaEsperada = new UsuarioResponseDTO(
                id,
                "Luccas Torres",
                "luccas.novo@email.com",
                PerfilUsuario.USER,
                null
        );

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findByEmail("admin@email.com"))
                .thenReturn(Optional.of(administrador));
        when(usuarioRepository.existsByEmailAndIdNot("luccas.novo@email.com", id))
                .thenReturn(false);
        when(passwordEncoder.encode("novaSenha123"))
                .thenReturn("nova-senha-criptografada");
        when(usuarioMapper.toResponseDTO(usuario)).thenReturn(respostaEsperada);

        // Act
        UsuarioResponseDTO resposta = usuarioService.atualizar(id, dados);

        // Assert
        assertNotNull(resposta);
        assertEquals("Luccas Torres", resposta.nome());
        assertEquals("luccas.novo@email.com", resposta.email());

        assertEquals("nova-senha-criptografada", usuario.getSenha());

        verify(usuarioRepository).findById(id);
        verify(usuarioRepository).findByEmail("admin@email.com");
        verify(usuarioRepository).existsByEmailAndIdNot("luccas.novo@email.com", id);
        verify(passwordEncoder).encode("novaSenha123");
        verify(usuarioMapper).toResponseDTO(usuario);
    }

    @Test
    void deveImpedirAtualizacaoComEmailDuplicado() {
        // Arrange

        /*
        O usuário existe.
        O e-mail informado já está sendo utilizado por outra pessoa.
        O serviço lança uma exceção HTTP 409 CONFLICT.
        A senha não é criptografada e a atualização não deve prosseguir.
        */
        UUID id = UUID.randomUUID();

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setNome("Luccas");
        usuario.setEmail("luccas@email.com");

        UsuarioEntity administrador = new UsuarioEntity();
        administrador.setEmail("admin@email.com");
        administrador.setPerfil(PerfilUsuario.ADMIN);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@email.com",
                        null
                )
        );

        UsuarioAtualizacaoDTO dados = new UsuarioAtualizacaoDTO(
                "Luccas Torres",
                "outro@email.com",
                "novaSenha123",
                null
        );

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findByEmail("admin@email.com"))
                .thenReturn(Optional.of(administrador));
        when(usuarioRepository.existsByEmailAndIdNot("outro@email.com", id))
                .thenReturn(true);

        // Act e Assert
        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.atualizar(id, dados)
        );

        assertEquals(HttpStatus.CONFLICT, excecao.getStatusCode());

        verify(usuarioRepository).findById(id);
        verify(usuarioRepository).findByEmail("admin@email.com");
        verify(usuarioRepository).existsByEmailAndIdNot("outro@email.com", id);
        verify(usuarioRepository, never()).save(any(UsuarioEntity.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void deveExcluirUsuarioComSucesso() {
        // Arrange
        /*
        O serviço procura o usuário pelo ID.
        Como o usuário existe, a exclusão é executada.
        O metodo delete() do repositório é chamado com o usuário encontrado.
        */
        UUID id = UUID.randomUUID();

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setNome("Luccas");
        usuario.setEmail("luccas@email.com");
        usuario.setPerfil(PerfilUsuario.USER);

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));

        // Act
        usuarioService.excluir(id);

        // Assert
        verify(usuarioRepository).findById(id);
        verify(usuarioRepository).delete(usuario);
    }

    @Test
    void deveLancarExcecaoAoExcluirUsuarioInexistente() {
        // Arrange
        /*
        O repositório não encontra o usuário.
        O serviço retorna uma exceção 404 NOT FOUND.
        O metodo de exclusão não é chamado.
        */
        UUID id = UUID.randomUUID();

        when(usuarioRepository.findById(id)).thenReturn(Optional.empty());

        // Act e Assert
        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.excluir(id)
        );

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());

        verify(usuarioRepository).findById(id);
        verify(usuarioRepository, never()).delete(any(UsuarioEntity.class));
    }


    @Test
    void deveAtualizarMeuPerfilComSucesso() {

        UUID id = UUID.randomUUID();

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(id);
        usuario.setNome("Luccas");
        usuario.setEmail("luccas@email.com");
        usuario.setSenha("senha-antiga");
        usuario.setPerfil(PerfilUsuario.USER);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "luccas@email.com",
                        null
                )
        );

        MeuPerfilAtualizacaoDTO dados = new MeuPerfilAtualizacaoDTO(
                "Luccas Torres",
                "luccas.novo@email.com",
                "novaSenha123"
        );

        UsuarioResponseDTO respostaEsperada = new UsuarioResponseDTO(
                id,
                "Luccas Torres",
                "luccas.novo@email.com",
                PerfilUsuario.USER,
                null
        );

        when(usuarioRepository.findByEmail("luccas@email.com"))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.existsByEmailAndIdNot(
                "luccas.novo@email.com", id))
                .thenReturn(false);

        when(passwordEncoder.encode("novaSenha123"))
                .thenReturn("senha-criptografada");

        when(usuarioMapper.toResponseDTO(usuario))
                .thenReturn(respostaEsperada);

        UsuarioResponseDTO resposta =
                usuarioService.atualizarMeuPerfil(dados);

        assertNotNull(resposta);
        assertEquals("Luccas Torres", resposta.nome());
        assertEquals("luccas.novo@email.com", resposta.email());
        assertEquals("senha-criptografada", usuario.getSenha());
        assertEquals(PerfilUsuario.USER, usuario.getPerfil());

        verify(usuarioRepository).findByEmail("luccas@email.com");
        verify(passwordEncoder).encode("novaSenha123");
        verify(usuarioMapper).toResponseDTO(usuario);
    }

    @Test
    void deveManterSenhaAtualQuandoNovaSenhaNaoForInformada() {

        UUID id = UUID.randomUUID();

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(id);
        usuario.setNome("Luccas");
        usuario.setEmail("luccas@email.com");
        usuario.setSenha("senha-criptografada");
        usuario.setPerfil(PerfilUsuario.USER);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "luccas@email.com",
                        null
                )
        );

        MeuPerfilAtualizacaoDTO dados = new MeuPerfilAtualizacaoDTO(
                "Luccas Atualizado",
                "luccas@email.com",
                null
        );

        when(usuarioRepository.findByEmail("luccas@email.com"))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.existsByEmailAndIdNot(
                "luccas@email.com", id))
                .thenReturn(false);

        when(usuarioMapper.toResponseDTO(usuario))
                .thenReturn(new UsuarioResponseDTO(
                        id,
                        "Luccas Atualizado",
                        "luccas@email.com",
                        PerfilUsuario.USER,
                        null
                ));

        usuarioService.atualizarMeuPerfil(dados);

        assertEquals("senha-criptografada", usuario.getSenha());

        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void deveImpedirAtualizacaoComEmailDeOutroUsuario() {

        UUID id = UUID.randomUUID();

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(id);
        usuario.setNome("Luccas");
        usuario.setEmail("luccas@email.com");
        usuario.setSenha("senha-antiga");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "luccas@email.com",
                        null
                )
        );

        MeuPerfilAtualizacaoDTO dados = new MeuPerfilAtualizacaoDTO(
                "Luccas",
                "outro@email.com",
                "novaSenha123"
        );

        when(usuarioRepository.findByEmail("luccas@email.com"))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.existsByEmailAndIdNot(
                "outro@email.com", id))
                .thenReturn(true);

        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.atualizarMeuPerfil(dados)
        );

        assertEquals(HttpStatus.CONFLICT, excecao.getStatusCode());

        verify(passwordEncoder, never()).encode(anyString());
        verify(usuarioMapper, never()).toResponseDTO(any(UsuarioEntity.class));
    }

}

package br.com.gestaousuarios.dominio.endereco.service;

import br.com.gestaousuarios.dominio.endereco.dto.EnderecoRequestDTO;
import br.com.gestaousuarios.dominio.endereco.dto.EnderecoResponseDTO;
import br.com.gestaousuarios.dominio.endereco.mapper.EnderecoMapper;
import br.com.gestaousuarios.dominio.endereco.model.EnderecoEntity;
import br.com.gestaousuarios.dominio.endereco.repository.EnderecoRepository;
import br.com.gestaousuarios.dominio.usuario.model.UsuarioEntity;
import br.com.gestaousuarios.dominio.usuario.repository.UsuarioRepository;
import br.com.gestaousuarios.infra.viacep.ViaCepResponseDTO;
import br.com.gestaousuarios.infra.viacep.ViaCepService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnderecoServiceTest {

    @Mock
    private EnderecoRepository enderecoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private EnderecoMapper enderecoMapper;

    @Mock
    private ViaCepService viaCepService;

    @InjectMocks
    private EnderecoService enderecoService;

    @Test
    void deveCadastrarEnderecoComSucesso() {
        // Arrange
       /*
        O serviço procura o usuário no banco.
        O serviço consulta o CEP pelo ViaCepService.
        O ViaCEP retorna os dados simulados do endereço.
        O serviço monta a entidade e solicita a gravação no repositório.
        O Mapper transforma a entidade em DTO de resposta.
        */
        UUID usuarioId = UUID.randomUUID();

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setNome("Luccas");
        usuario.setEmail("luccas@email.com");

        EnderecoRequestDTO dados = new EnderecoRequestDTO(
                null,
                "123",
                "Apartamento 10",
                null,
                null,
                null,
                "01001000"
        );

        ViaCepResponseDTO dadosViaCep = new ViaCepResponseDTO(
                "01001-000",
                "Praça da Sé",
                "",
                "Sé",
                "São Paulo",
                "SP",
                false
        );

        EnderecoEntity enderecoSalvo = new EnderecoEntity();

        EnderecoResponseDTO respostaEsperada = new EnderecoResponseDTO(
                UUID.randomUUID(),
                "Praça da Sé",
                "123",
                "Apartamento 10",
                "Sé",
                "São Paulo",
                "SP",
                "01001-000"
        );

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(viaCepService.consultarCep("01001000"))
                .thenReturn(dadosViaCep);

        when(enderecoRepository.save(any(EnderecoEntity.class)))
                .thenReturn(enderecoSalvo);

        when(enderecoMapper.toResponseDTO(enderecoSalvo))
                .thenReturn(respostaEsperada);

        // Act
        EnderecoResponseDTO resposta =
                enderecoService.cadastrar(usuarioId, dados);

        // Assert
        assertNotNull(resposta);
        assertEquals("Praça da Sé", resposta.logradouro());
        assertEquals("São Paulo", resposta.cidade());
        assertEquals("123", resposta.numero());

        verify(usuarioRepository).findById(usuarioId);
        verify(viaCepService).consultarCep("01001000");
        verify(enderecoRepository).save(any(EnderecoEntity.class));
        verify(enderecoMapper).toResponseDTO(enderecoSalvo);
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoExistir() {
        // Arrange
        /*
        O serviço tenta localizar o usuário.
        O usuário não existe, então retorna 404 NOT FOUND.
        O ViaCEP não é chamado.
        Nenhum endereço é salvo.
        */
        UUID usuarioId = UUID.randomUUID();

        EnderecoRequestDTO dados = new EnderecoRequestDTO(
                null,
                "123",
                null,
                null,
                null,
                null,
                "01001000"
        );

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.empty());

        // Act e Assert
        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.cadastrar(usuarioId, dados)
        );

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());

        verify(usuarioRepository).findById(usuarioId);
        verify(viaCepService, never()).consultarCep(anyString());
        verify(enderecoRepository, never()).save(any(EnderecoEntity.class));
    }

    @Test
    void deveListarEnderecosPorUsuarioComSucesso() {
        // Arrange
        /*
        Verificamos se o usuário existe.
        Buscamos os endereços pelo ID dele.
        O Mapper converte as entidades em DTOs.
        Conferimos se a lista retornada contém os dados esperados.
        */
        UUID usuarioId = UUID.randomUUID();

        EnderecoEntity endereco = new EnderecoEntity();
        endereco.setLogradouro("Praça da Sé");
        endereco.setNumero("123");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");

        EnderecoResponseDTO respostaEsperada = new EnderecoResponseDTO(
                UUID.randomUUID(),
                "Praça da Sé",
                "123",
                "Apartamento 10",
                "Sé",
                "São Paulo",
                "SP",
                "01001-000"
        );

        when(usuarioRepository.existsById(usuarioId)).thenReturn(true);

        when(enderecoRepository.findByUsuarioId(usuarioId))
                .thenReturn(List.of(endereco));

        when(enderecoMapper.toResponseDTO(endereco))
                .thenReturn(respostaEsperada);

        // Act
        List<EnderecoResponseDTO> resposta =
                enderecoService.listarPorUsuario(usuarioId);

        // Assert
        assertNotNull(resposta);
        assertEquals(1, resposta.size());
        assertEquals("Praça da Sé", resposta.get(0).logradouro());
        assertEquals("São Paulo", resposta.get(0).cidade());

        verify(usuarioRepository).existsById(usuarioId);
        verify(enderecoRepository).findByUsuarioId(usuarioId);
        verify(enderecoMapper).toResponseDTO(endereco);
    }

    @Test
    void deveLancarExcecaoAoListarEnderecosDeUsuarioInexistente() {
        // Arrange
        /*
        O serviço verifica se o usuário existe.
        Se não existir, lança 404 NOT FOUND.
        A consulta dos endereços não é executada.
        */
        UUID usuarioId = UUID.randomUUID();

        when(usuarioRepository.existsById(usuarioId))
                .thenReturn(false);

        // Act e Assert
        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.listarPorUsuario(usuarioId)
        );

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());

        verify(usuarioRepository).existsById(usuarioId);
        verify(enderecoRepository, never()).findByUsuarioId(usuarioId);
    }

    @Test
    void deveBuscarEnderecoPorIdComSucesso() {
        // Arrange
        /*
        O repositório encontra o endereço pelo ID.
        O Mapper transforma a entidade em DTO.
        O serviço retorna os dados corretos.
        */
        UUID id = UUID.randomUUID();

        EnderecoEntity endereco = new EnderecoEntity();
        endereco.setLogradouro("Praça da Sé");
        endereco.setNumero("123");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");

        EnderecoResponseDTO respostaEsperada = new EnderecoResponseDTO(
                id,
                "Praça da Sé",
                "123",
                "Apartamento 10",
                "Sé",
                "São Paulo",
                "SP",
                "01001-000"
        );

        when(enderecoRepository.findById(id))
                .thenReturn(Optional.of(endereco));

        when(enderecoMapper.toResponseDTO(endereco))
                .thenReturn(respostaEsperada);

        // Act
        EnderecoResponseDTO resposta = enderecoService.buscarPorId(id);

        // Assert
        assertNotNull(resposta);
        assertEquals(id, resposta.id());
        assertEquals("Praça da Sé", resposta.logradouro());
        assertEquals("São Paulo", resposta.cidade());

        verify(enderecoRepository).findById(id);
        verify(enderecoMapper).toResponseDTO(endereco);
    }

    @Test
    void deveLancarExcecaoQuandoEnderecoNaoExistir() {
        // Arrange
        /*
        O endereço não é encontrado no banco.
        O serviço lança 404 NOT FOUND.
        O Mapper não é chamado, pois não existe entidade para converter.
        */
        UUID id = UUID.randomUUID();

        when(enderecoRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act e Assert
        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.buscarPorId(id)
        );

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());

        verify(enderecoRepository).findById(id);
        verify(enderecoMapper, never())
                .toResponseDTO(any(EnderecoEntity.class));
    }

    @Test
    void deveAtualizarEnderecoComSucesso() {
        // Arrange
        /*
        O endereço é encontrado pelo ID.
        O CEP é consultado novamente no ViaCEP.
        Os dados do endereço são atualizados.
        O Mapper retorna o DTO atualizado.
        */
        UUID id = UUID.randomUUID();

        EnderecoEntity endereco = new EnderecoEntity();
        endereco.setLogradouro("Rua Antiga");
        endereco.setNumero("10");
        endereco.setCidade("São Paulo");

        EnderecoRequestDTO dados = new EnderecoRequestDTO(
                null,
                "200",
                "Apartamento 20",
                null,
                null,
                null,
                "01001000"
        );

        ViaCepResponseDTO dadosViaCep = new ViaCepResponseDTO(
                "01001-000",
                "Praça da Sé",
                "",
                "Sé",
                "São Paulo",
                "SP",
                false
        );

        EnderecoResponseDTO respostaEsperada = new EnderecoResponseDTO(
                id,
                "Praça da Sé",
                "200",
                "Apartamento 20",
                "Sé",
                "São Paulo",
                "SP",
                "01001-000"
        );

        when(enderecoRepository.findById(id))
                .thenReturn(Optional.of(endereco));

        when(viaCepService.consultarCep("01001000"))
                .thenReturn(dadosViaCep);

        when(enderecoMapper.toResponseDTO(endereco))
                .thenReturn(respostaEsperada);

        // Act
        EnderecoResponseDTO resposta = enderecoService.atualizar(id, dados);

        // Assert
        assertNotNull(resposta);
        assertEquals("Praça da Sé", resposta.logradouro());
        assertEquals("200", resposta.numero());
        assertEquals("São Paulo", resposta.cidade());

        assertEquals("Praça da Sé", endereco.getLogradouro());
        assertEquals("200", endereco.getNumero());

        verify(enderecoRepository).findById(id);
        verify(viaCepService).consultarCep("01001000");
        verify(enderecoMapper).toResponseDTO(endereco);
    }

    @Test
    void deveLancarExcecaoAoAtualizarEnderecoInexistente() {
        // Arrange
        /*
        O endereço não existe.
        O serviço retorna 404 NOT FOUND.
        O ViaCEP não é consultado.
        Nenhuma conversão para DTO acontece.
        */
        UUID id = UUID.randomUUID();

        EnderecoRequestDTO dados = new EnderecoRequestDTO(
                null,
                "200",
                null,
                null,
                null,
                null,
                "01001000"
        );

        when(enderecoRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act e Assert
        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.atualizar(id, dados)
        );

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());

        verify(enderecoRepository).findById(id);
        verify(viaCepService, never()).consultarCep(anyString());
        verify(enderecoMapper, never())
                .toResponseDTO(any(EnderecoEntity.class));
    }

    @Test
    void deveExcluirEnderecoComSucesso() {
        // Arrange
        /*
        O serviço procura o endereço pelo ID.
        Encontra a entidade.
        Executa a exclusão no repositório.
        */
        UUID id = UUID.randomUUID();

        EnderecoEntity endereco = new EnderecoEntity();
        endereco.setLogradouro("Praça da Sé");
        endereco.setNumero("123");

        when(enderecoRepository.findById(id))
                .thenReturn(Optional.of(endereco));

        // Act
        enderecoService.excluir(id);

        // Assert
        verify(enderecoRepository).findById(id);
        verify(enderecoRepository).delete(endereco);
    }

    @Test
    void deveLancarExcecaoAoExcluirEnderecoInexistente() {
        // Arrange
        /*
        O endereço não é encontrado.
        O serviço lança 404 NOT FOUND.
        O metodo delete() não é executado.
        */
        UUID id = UUID.randomUUID();

        when(enderecoRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act e Assert
        ResponseStatusException excecao = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.excluir(id)
        );

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());

        verify(enderecoRepository).findById(id);
        verify(enderecoRepository, never()).delete(any(EnderecoEntity.class));
    }
}
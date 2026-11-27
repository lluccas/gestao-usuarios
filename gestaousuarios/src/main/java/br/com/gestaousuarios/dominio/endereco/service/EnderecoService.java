package br.com.gestaousuarios.dominio.endereco.service;

import br.com.gestaousuarios.dominio.endereco.dto.EnderecoRequestDTO;
import br.com.gestaousuarios.dominio.endereco.dto.EnderecoResponseDTO;
import br.com.gestaousuarios.dominio.endereco.mapper.EnderecoMapper;
import br.com.gestaousuarios.dominio.endereco.model.EnderecoEntity;
import br.com.gestaousuarios.dominio.endereco.repository.EnderecoRepository;
import br.com.gestaousuarios.dominio.usuario.model.UsuarioEntity;
import br.com.gestaousuarios.dominio.usuario.repository.UsuarioRepository;
import br.com.gestaousuarios.infra.viacep.ViaCepResponseDTO;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import br.com.gestaousuarios.infra.viacep.ViaCepService;

import java.util.List;
import java.util.UUID;

@Service
public class EnderecoService {

    private final EnderecoRepository enderecoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EnderecoMapper enderecoMapper;
    private final ViaCepService viaCepService;

    public EnderecoService(
            EnderecoRepository enderecoRepository,
            UsuarioRepository usuarioRepository,
            EnderecoMapper enderecoMapper, ViaCepService viaCepService) {

        this.enderecoRepository = enderecoRepository;
        this.usuarioRepository = usuarioRepository;
        this.enderecoMapper = enderecoMapper;
        this.viaCepService = viaCepService;
    }

    @Transactional
    public EnderecoResponseDTO cadastrar(UUID usuarioId, EnderecoRequestDTO dados) {

        UsuarioEntity usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado."
                ));

        ViaCepResponseDTO enderecoViaCep =
                viaCepService.consultarCep(dados.cep());
        EnderecoEntity endereco = new EnderecoEntity();

        endereco.setLogradouro(enderecoViaCep.logradouro());
        endereco.setBairro(enderecoViaCep.bairro());
        endereco.setCidade(enderecoViaCep.localidade());
        endereco.setEstado(enderecoViaCep.uf());
        endereco.setNumero(dados.numero());
        endereco.setComplemento(dados.complemento());
        endereco.setCep(enderecoViaCep.cep());

        endereco.setUsuario(usuario);

        EnderecoEntity enderecoSalvo = enderecoRepository.save(endereco);

        return enderecoMapper.toResponseDTO(enderecoSalvo);
    }

    @Transactional(readOnly = true)
    public List<EnderecoResponseDTO> listarPorUsuario(UUID usuarioId) {

        if (!usuarioRepository.existsById(usuarioId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuário não encontrado."
            );
        }

        return enderecoRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(enderecoMapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public EnderecoResponseDTO buscarPorId(UUID id) {

        EnderecoEntity endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Endereço não encontrado."
                ));

        return enderecoMapper.toResponseDTO(endereco);
    }

    @Transactional
    public EnderecoResponseDTO atualizar(UUID id, EnderecoRequestDTO dados) {

        EnderecoEntity endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Endereço não encontrado."
                ));

        ViaCepResponseDTO enderecoViaCep =
                viaCepService.consultarCep(dados.cep());

        endereco.setLogradouro(enderecoViaCep.logradouro());
        endereco.setBairro(enderecoViaCep.bairro());
        endereco.setCidade(enderecoViaCep.localidade());
        endereco.setEstado(enderecoViaCep.uf());
        endereco.setCep(enderecoViaCep.cep());
        endereco.setNumero(dados.numero());
        endereco.setComplemento(dados.complemento());

        return enderecoMapper.toResponseDTO(endereco);
    }

    @Transactional
    public void excluir(UUID id) {

        EnderecoEntity endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Endereço não encontrado."
                ));

        enderecoRepository.delete(endereco);
    }
}
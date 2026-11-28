
package br.com.gestaousuarios.dominio.usuario.service;

import br.com.gestaousuarios.dominio.usuario.dto.UsuarioAtualizacaoDTO;
import br.com.gestaousuarios.dominio.usuario.dto.UsuarioRequestDTO;
import br.com.gestaousuarios.dominio.usuario.dto.UsuarioResponseDTO;
import br.com.gestaousuarios.dominio.usuario.mapper.UsuarioMapper;
import br.com.gestaousuarios.dominio.usuario.model.PerfilUsuario;
import br.com.gestaousuarios.dominio.usuario.model.UsuarioEntity;
import br.com.gestaousuarios.dominio.usuario.repository.UsuarioRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import br.com.gestaousuarios.dominio.usuario.dto.MeuPerfilAtualizacaoDTO;

import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            UsuarioMapper usuarioMapper,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dados) {

        if (usuarioRepository.existsByEmail(dados.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este e-mail já está cadastrado."
            );
        }

        UsuarioEntity usuario = new UsuarioEntity();

        usuario.setNome(dados.nome());
        usuario.setEmail(dados.email());
        usuario.setSenha(passwordEncoder.encode(dados.senha()));

        UsuarioEntity usuarioSalvo = usuarioRepository.save(usuario);

        return usuarioMapper.toResponseDTO(usuarioSalvo);
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(UUID id) {

        UsuarioEntity usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado."
                ));

        return usuarioMapper.toResponseDTO(usuario);
    }


    @Transactional(readOnly = true)
    public Page<UsuarioResponseDTO> listar(
            Pageable pageable,
            PerfilUsuario perfil) {

        Page<UsuarioEntity> usuarios;

        if (perfil == null) {
            usuarios = usuarioRepository.findAll(pageable);
        } else {
            usuarios = usuarioRepository.findByPerfil(perfil, pageable);
        }

        return usuarios.map(usuarioMapper::toResponseDTO);
    }

    @Transactional
    public UsuarioResponseDTO atualizar(UUID id, UsuarioAtualizacaoDTO dados) {

        UsuarioEntity usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado."
                ));

        UsuarioEntity usuarioAutenticado = buscarUsuarioAutenticado();

        boolean administrador =
                usuarioAutenticado.getPerfil() == PerfilUsuario.ADMIN;

        if (dados.perfil() != null && !administrador) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Somente administradores podem alterar perfis."
            );
        }

        if (usuarioRepository.existsByEmailAndIdNot(dados.email(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este e-mail já está sendo utilizado por outro usuário."
            );
        }

        usuario.setNome(dados.nome());
        usuario.setEmail(dados.email());

        if (dados.senha() != null && !dados.senha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(dados.senha()));
        }

        if (administrador && dados.perfil() != null) {

            if (usuario.getPerfil() == PerfilUsuario.ADMIN
                    && dados.perfil() == PerfilUsuario.USER
                    && usuarioRepository.countByPerfil(PerfilUsuario.ADMIN) <= 1) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Não é possível rebaixar o último administrador."
                );
            }

            usuario.setPerfil(dados.perfil());
        }

        return usuarioMapper.toResponseDTO(usuario);
    }

    @Transactional
    public void excluir(UUID id) {

        UsuarioEntity usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado."
                ));

        if (usuario.getPerfil() == PerfilUsuario.ADMIN
                && usuarioRepository.countByPerfil(PerfilUsuario.ADMIN) <= 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é possível excluir o último administrador."
            );
        }

        usuarioRepository.delete(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorEmail(String email) {

        UsuarioEntity usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuário não encontrado."
                ));

        return usuarioMapper.toResponseDTO(usuario);
    }

    private UsuarioEntity buscarUsuarioAutenticado() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuário autenticado não encontrado."
                ));
    }

    @Transactional
    public UsuarioResponseDTO atualizarMeuPerfil(MeuPerfilAtualizacaoDTO dados) {
        /*
        buscarUsuarioAutenticado(): identifica quem está logado pelo JWT.
        existsByEmailAndIdNot(): impede utilizar o e-mail de outra pessoa.
        setNome() e setEmail(): atualizam os dados pessoais.
        passwordEncoder.encode(): criptografa a nova senha com BCrypt.
        Não alteramos o perfil do usuário.
        */
        UsuarioEntity usuario = buscarUsuarioAutenticado();

        if (usuarioRepository.existsByEmailAndIdNot(
                dados.email(), usuario.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este e-mail já está sendo utilizado por outro usuário."
            );
        }

        usuario.setNome(dados.nome());
        usuario.setEmail(dados.email());

        if (dados.senha() != null && !dados.senha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(dados.senha()));
        }

        return usuarioMapper.toResponseDTO(usuario);
    }
}

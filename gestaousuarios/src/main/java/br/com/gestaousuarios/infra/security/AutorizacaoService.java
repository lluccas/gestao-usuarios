package br.com.gestaousuarios.infra.security;

import br.com.gestaousuarios.dominio.usuario.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;
import br.com.gestaousuarios.dominio.endereco.repository.EnderecoRepository;

@Service
public class AutorizacaoService {

    private final UsuarioRepository usuarioRepository;
    private final EnderecoRepository enderecoRepository;

    public AutorizacaoService(
            UsuarioRepository usuarioRepository,
            EnderecoRepository enderecoRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.enderecoRepository = enderecoRepository;
    }

    /*
    SecurityContextHolder: acessa o contexto de segurança da requisição atual.
    getAuthentication(): recupera a autenticação registrada pelo nosso filtro JWT.
    getName(): retorna o identificador do usuário autenticado. No nosso projeto, é o e-mail.
    */
    public String obterEmailUsuarioAutenticado() {
        /*
        SecurityContextHolder acessa o contexto de segurança da requisição atual.
        getAuthentication() recupera quem está autenticado.
        getName() retorna o identificador do usuário — no nosso caso, o e-mail.
        */
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication.getName();
    }

    public boolean usuarioTemAcesso(UUID usuarioId) {
        /*
        Se o usuário for ADMIN, pode acessar qualquer cadastro.
        Se for USER, só pode acessar o cadastro cujo ID é o dele.
        Se não encontrar o usuário no banco, retorna false.
        */
        String email = obterEmailUsuarioAutenticado();

        return usuarioRepository.findByEmail(email)
                .map(usuario ->
                        usuario.getPerfil().name().equals("ADMIN")
                                || usuario.getId().equals(usuarioId)
                )
                .orElse(false);
    }

    public boolean enderecoTemAcesso(UUID enderecoId) {
        /*
        Localiza o endereço pelo ID.
        Verifica se pertence ao usuário autenticado.
        Permite também o acesso se o usuário for ADMIN.
        Se o endereço não existir, retorna false.
        */
        String email = obterEmailUsuarioAutenticado();

        return enderecoRepository.findById(enderecoId)
                .map(endereco ->
                        endereco.getUsuario().getEmail().equals(email)
                                || usuarioRepository.findByEmail(email)
                                .map(usuario -> usuario.getPerfil().name().equals("ADMIN"))
                                .orElse(false)
                )
                .orElse(false);
    }
}
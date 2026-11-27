package br.com.gestaousuarios.infra.security;

import br.com.gestaousuarios.dominio.usuario.model.UsuarioEntity;
import br.com.gestaousuarios.dominio.usuario.repository.UsuarioRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


/*
UserDetailsService: interface do Spring Security para carregar usuários.
loadUserByUsername: procura o usuário pelo e-mail no banco.
UsernameNotFoundException: é lançada quando o usuário não existe.
User.builder(): transforma nossa entidade em um usuário que o Spring Security consegue reconhecer.
roles(): registra o perfil, como ROLE_USER ou ROLE_ADMIN.
*/
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        /*
        UserDetailsService: interface do Spring Security para carregar usuários.
        loadUserByUsername: procura o usuário pelo e-mail no banco.
        UsernameNotFoundException: é lançada quando o usuário não existe.
        User.builder(): transforma nossa entidade em um usuário que o Spring Security consegue reconhecer.
        roles(): registra o perfil, como ROLE_USER ou ROLE_ADMIN.
        */
        UsuarioEntity usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuário não encontrado."
                ));

        return User.builder()
                .username(usuario.getEmail())
                .password(usuario.getSenha())
                .roles(usuario.getPerfil().name())
                .build();
    }
}

package br.com.gestaousuarios.infra.security;

import br.com.gestaousuarios.dominio.endereco.repository.EnderecoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import br.com.gestaousuarios.dominio.usuario.model.UsuarioEntity;
import br.com.gestaousuarios.dominio.usuario.model.PerfilUsuario;
import br.com.gestaousuarios.dominio.usuario.repository.UsuarioRepository;
import org.springframework.http.HttpHeaders;
import br.com.gestaousuarios.dominio.usuario.dto.UsuarioAtualizacaoDTO;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import br.com.gestaousuarios.dominio.endereco.model.EnderecoEntity;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/*
PasswordEncoder: interface responsável por criptografar e verificar senhas.
new SecurityConfig(): instancia nossa configuração de segurança.
passwordEncoder(): chama o método que retorna o BCryptPasswordEncoder.
*/
@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private EnderecoRepository enderecoRepository;

    @Autowired
    private JwtProperties jwtProperties;

    private EnderecoEntity criarEndereco(UsuarioEntity usuario) {
        EnderecoEntity endereco = new EnderecoEntity();

        endereco.setLogradouro("Rua de Teste");
        endereco.setNumero("100");
        endereco.setComplemento("Apto 10");
        endereco.setBairro("Centro");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");
        endereco.setCep("01001000");
        endereco.setUsuario(usuario);

        return enderecoRepository.save(endereco);
    }

    /*
    Cria uma entidade de usuário.
    Define nome e e-mail.
    Criptografa a senha com BCrypt.
    Define o perfil ADMIN ou USER.
    Salva o usuário no banco de dados.
    */
    private UsuarioEntity criarUsuario(
            String nome,
            String email,
            PerfilUsuario perfil
    ) {
        UsuarioEntity usuario = new UsuarioEntity();

        usuario.setNome(nome);
        usuario.setEmail(
                email.replace("@", "." + java.util.UUID.randomUUID() + "@")
        );
        usuario.setSenha(passwordEncoder.encode("Senha123!"));
        usuario.setPerfil(perfil);

        return usuarioRepository.save(usuario);
    }

    @Test
    void deveCriptografarSenhaComSucesso() {
        /*
        encode(): gera o hash BCrypt da senha.
        assertNotNull(): garante que o hash foi gerado.
        assertNotEquals(): confirma que o hash é diferente da senha original.
        matches(): verifica se a senha original corresponde ao hash armazenado.
        */
        String senha = "MinhaSenha123";

        String senhaCriptografada = passwordEncoder.encode(senha);

        assertNotNull(senhaCriptografada);
        assertNotEquals(senha, senhaCriptografada);
        assertTrue(passwordEncoder.matches(senha, senhaCriptografada));
    }

    @Test
    void deveGerarHashesDiferentesParaAMesmaSenha() {
        /*
        Os dois hashes devem ser diferentes, mesmo usando a mesma senha.
        A senha original deve ser validada corretamente contra ambos.
        */
        String senha = "MinhaSenha123";

        String primeiroHash = passwordEncoder.encode(senha);
        String segundoHash = passwordEncoder.encode(senha);

        assertNotEquals(primeiroHash, segundoHash);

        assertTrue(passwordEncoder.matches(senha, primeiroHash));
        assertTrue(passwordEncoder.matches(senha, segundoHash));
    }

    @Test
    void naoDeveValidarSenhaIncorreta() {
        /*
        Criptografamos a senha original.
        Tentamos validar uma senha diferente.
        assertFalse() garante que o BCrypt rejeitou a senha incorreta.
        */
        String senhaOriginal = "MinhaSenha123";
        String senhaIncorreta = "SenhaErrada456";

        String senhaCriptografada = passwordEncoder.encode(senhaOriginal);

        assertFalse(passwordEncoder.matches(
                senhaIncorreta,
                senhaCriptografada
        ));
    }

    @Test
    void deveBloquearAcessoSemAutenticacao() throws Exception {
        /*
        get(): simula uma requisição GET.
        /rota-protegida: representa uma rota não liberada.
        isUnauthorized(): verifica se o Spring Security bloqueou o acesso com HTTP 401.
        */
        mockMvc.perform(get("/rota-protegida"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void devePermitirAcessoSemAutenticacaoEmRotaPublica() throws Exception {
        /*
        Se a segurança bloquear a requisição, teremos HTTP 401.
        Se a segurança permitir o acesso, o Spring chegará à validação do DTO e retornará HTTP 400.
        */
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
    }

    @Test
    void deveBloquearGetDeUsuariosSemAutenticacao() throws Exception {

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void devePermitirAdminListarUsuarios() throws Exception {
        /*
        Criamos um usuário com perfil ADMIN.
        Geramos um JWT para esse usuário.
        Enviamos o token no cabeçalho Authorization.
        Fazemos uma requisição GET para listar usuários.
        Esperamos HTTP 200 (OK).
        */
        UsuarioEntity admin = criarUsuario(
                "Administrador",
                "admin.teste@gestao.com",
                PerfilUsuario.ADMIN
        );

        String token = jwtService.gerarToken(admin.getEmail(), "ADMIN");

        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void deveBloquearUserListarUsuarios() throws Exception {
        /*
        O usuário consegue se autenticar com o token.
        O Spring identifica que ele possui ROLE_USER.
        A regra @PreAuthorize("hasRole('ADMIN')") bloqueia a listagem.
        */
        UsuarioEntity usuario = criarUsuario(
                "Usuário Comum",
                "user.teste@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuario.getEmail(), "USER");

        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirUserConsultarProprioUsuario() throws Exception {
        /*
        Criamos um usuário comum.
        Geramos o JWT dele.
        Tentamos consultar o próprio cadastro.
        Esperamos HTTP 200 OK.
        */
        UsuarioEntity usuario = criarUsuario(
                "Usuário Comum",
                "user.consulta@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuario.getEmail(), "USER");

        mockMvc.perform(get("/api/usuarios/{id}", usuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void deveBloquearUserConsultarOutroUsuario() throws Exception {

        UsuarioEntity usuarioLogado = criarUsuario(
                "Usuário Logado",
                "logado@gestao.com",
                PerfilUsuario.USER
        );

        UsuarioEntity outroUsuario = criarUsuario(
                "Outro Usuário",
                "outro@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuarioLogado.getEmail(), "USER");

        mockMvc.perform(get("/api/usuarios/{id}", outroUsuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirUserAtualizarProprioUsuario() throws Exception {
        UsuarioEntity usuario = criarUsuario(
                "Usuário Original",
                "atualizar@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuario.getEmail(), "USER");

        String novoEmail = "atualizado."
                + java.util.UUID.randomUUID()
                + "@gestao.com";

        mockMvc.perform(put("/api/usuarios/{id}", usuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "Usuário Atualizado",
                                "email": "%s",
                                "senha": null
                            }
                            """.formatted(novoEmail)))
                .andExpect(status().isOk());
    }

    @Test
    void deveBloquearUserAtualizarOutroUsuario() throws Exception {

        UsuarioEntity usuarioLogado = criarUsuario(
                "Usuário Logado",
                "logado.atualizacao@gestao.com",
                PerfilUsuario.USER
        );

        UsuarioEntity outroUsuario = criarUsuario(
                "Outro Usuário",
                "outro.atualizacao@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuarioLogado.getEmail(), "USER");

        mockMvc.perform(put("/api/usuarios/{id}", outroUsuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "nome": "Nome Modificado",
                            "email": "modificado@gestao.com",
                            "senha": null
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirUserExcluirProprioUsuario() throws Exception {
        UsuarioEntity usuario = criarUsuario(
                "Usuário Original",
                "excluir.proprio@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuario.getEmail(), "USER");

        mockMvc.perform(delete("/api/usuarios/{id}", usuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveBloquearUserExcluirOutroUsuario() throws Exception {

        UsuarioEntity usuarioLogado = criarUsuario(
                "Usuário Logado",
                "logado.exclusao@gestao.com",
                PerfilUsuario.USER
        );

        UsuarioEntity outroUsuario = criarUsuario(
                "Outro Usuário",
                "outro.exclusao@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuarioLogado.getEmail(), "USER");

        mockMvc.perform(delete("/api/usuarios/{id}", outroUsuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirAdminAtualizarOutroUsuario() throws Exception {
        UsuarioEntity admin = criarUsuario(
                "Administrador",
                "admin.atualizar@gestao.com",
                PerfilUsuario.ADMIN
        );

        UsuarioEntity outroUsuario = criarUsuario(
                "Usuário Comum",
                "usuario.atualizar@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(admin.getEmail(), "ADMIN");

        String novoEmail = "admin.alterado."
                + java.util.UUID.randomUUID()
                + "@gestao.com";

        mockMvc.perform(put("/api/usuarios/{id}", outroUsuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "nome": "Usuário Alterado pelo Admin",
                        "email": "%s",
                        "senha": null
                    }
                    """.formatted(novoEmail)))
                .andExpect(status().isOk());
    }

    @Test
    void devePermitirAdminExcluirOutroUsuario() throws Exception {
        UsuarioEntity admin = criarUsuario(
                "Administrador",
                "admin.excluir@gestao.com",
                PerfilUsuario.ADMIN
        );

        UsuarioEntity outroUsuario = criarUsuario(
                "Usuário Comum",
                "usuario.excluir@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(admin.getEmail(), "ADMIN");

        mockMvc.perform(delete("/api/usuarios/{id}", outroUsuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void devePermitirUserListarPropriosEnderecos() throws Exception {
        UsuarioEntity usuario = criarUsuario(
                "Usuário Comum",
                "user.endereco@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuario.getEmail(), "USER");

        mockMvc.perform(get("/api/usuarios/{usuarioId}/enderecos", usuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void deveBloquearUserListarEnderecosDeOutroUsuario() throws Exception {
        UsuarioEntity usuarioLogado = criarUsuario(
                "Usuário Logado",
                "user.logado.endereco@gestao.com",
                PerfilUsuario.USER
        );

        UsuarioEntity outroUsuario = criarUsuario(
                "Outro Usuário",
                "user.outro.endereco@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuarioLogado.getEmail(), "USER");

        mockMvc.perform(get("/api/usuarios/{usuarioId}/enderecos", outroUsuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirAdminListarEnderecosDeOutroUsuario() throws Exception {
        UsuarioEntity admin = criarUsuario(
                "Administrador",
                "admin.endereco@gestao.com",
                PerfilUsuario.ADMIN
        );

        UsuarioEntity outroUsuario = criarUsuario(
                "Usuário Comum",
                "usuario.endereco.admin@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(admin.getEmail(), "ADMIN");

        mockMvc.perform(get("/api/usuarios/{usuarioId}/enderecos", outroUsuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void devePermitirUserCadastrarProprioEndereco() throws Exception {
        UsuarioEntity usuario = criarUsuario(
                "Usuário Comum",
                "user.cadastro.endereco@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuario.getEmail(), "USER");

        mockMvc.perform(post("/api/usuarios/{usuarioId}/enderecos", usuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "cep": "01001000",
                        "numero": "100",
                        "complemento": "Apto 10"
                    }
                    """))
                .andExpect(status().isCreated());
    }

    @Test
    void deveBloquearUserCadastrarEnderecoParaOutroUsuario() throws Exception {
        UsuarioEntity usuarioLogado = criarUsuario(
                "Usuário Logado",
                "user.logado.cadastro@gestao.com",
                PerfilUsuario.USER
        );

        UsuarioEntity outroUsuario = criarUsuario(
                "Outro Usuário",
                "user.outro.cadastro@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuarioLogado.getEmail(), "USER");

        mockMvc.perform(post("/api/usuarios/{usuarioId}/enderecos", outroUsuario.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "cep": "01001000",
                        "numero": "100",
                        "complemento": "Apto 10"
                    }
                    """))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearUserConsultarEnderecoDeOutroUsuario() throws Exception {
        UsuarioEntity usuarioLogado = criarUsuario(
                "Usuário Logado",
                "user.consulta.endereco@gestao.com",
                PerfilUsuario.USER
        );

        UsuarioEntity outroUsuario = criarUsuario(
                "Outro Usuário",
                "outro.consulta.endereco@gestao.com",
                PerfilUsuario.USER
        );

        EnderecoEntity endereco = criarEndereco(outroUsuario);

        String token = jwtService.gerarToken(usuarioLogado.getEmail(), "USER");

        mockMvc.perform(get("/api/enderecos/{id}", endereco.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearUserAtualizarEnderecoDeOutroUsuario() throws Exception {
        UsuarioEntity usuarioLogado = criarUsuario(
                "Usuário Logado",
                "user.atualiza.endereco@gestao.com",
                PerfilUsuario.USER
        );

        UsuarioEntity outroUsuario = criarUsuario(
                "Outro Usuário",
                "outro.atualiza.endereco@gestao.com",
                PerfilUsuario.USER
        );

        EnderecoEntity endereco = criarEndereco(outroUsuario);

        String token = jwtService.gerarToken(usuarioLogado.getEmail(), "USER");

        mockMvc.perform(put("/api/enderecos/{id}", endereco.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "cep": "01001000",
                        "numero": "200",
                        "complemento": "Apto 20"
                    }
                    """))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearUserExcluirEnderecoDeOutroUsuario() throws Exception {
        UsuarioEntity usuarioLogado = criarUsuario(
                "Usuário Logado",
                "user.exclui.endereco@gestao.com",
                PerfilUsuario.USER
        );

        UsuarioEntity outroUsuario = criarUsuario(
                "Outro Usuário",
                "outro.exclui.endereco@gestao.com",
                PerfilUsuario.USER
        );

        EnderecoEntity endereco = criarEndereco(outroUsuario);

        String token = jwtService.gerarToken(usuarioLogado.getEmail(), "USER");

        mockMvc.perform(delete("/api/enderecos/{id}", endereco.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearAcessoComTokenDeUsuarioExcluido() throws Exception {
        /*
        Cria um usuário.
        Gera um JWT válido para ele.
        Exclui o usuário do banco.
        Tenta acessar a listagem com o token antigo.
        Espera 401 Unauthorized, pois o usuário não está mais autenticado.
        */
        UsuarioEntity usuario = criarUsuario(
                "Usuário Excluído",
                "usuario.excluido@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuario.getEmail(), "USER");

        usuarioRepository.delete(usuario);

        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveBloquearAcessoComTokenAdulterado() throws Exception {
        /*
        O token é adulterado.
        O filtro identifica que ele não é válido.
        A requisição continua sem autenticação.
        O Spring Security bloqueia o acesso com 401 Unauthorized.
        */
        UsuarioEntity usuario = criarUsuario(
                "Usuário Teste",
                "usuario.token.adulterado@gestao.com",
                PerfilUsuario.USER
        );

        String token = jwtService.gerarToken(usuario.getEmail(), "USER");

        String tokenAdulterado = token.substring(0, token.length() - 5) + "12345";

        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdulterado))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveBloquearAcessoComTokenExpirado() throws Exception {
        /*
        issuedAt: define quando o token foi criado.
        expiration: define quando ele expirou.
        signWith: assina o token com a chave real da aplicação.
        401: confirma que o token expirado não permite autenticação.
        */
        UsuarioEntity usuario = criarUsuario(
                "Usuário Teste",
                "usuario.token.expirado@gestao.com",
                PerfilUsuario.USER
        );

        String token = Jwts.builder()
                .subject(usuario.getEmail())
                .claim("perfil", "USER")
                .issuedAt(new Date(System.currentTimeMillis() - 10000))
                .expiration(new Date(System.currentTimeMillis() - 5000))
                .signWith(Keys.hmacShaKeyFor(
                        jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8)
                ))
                .compact();

        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }
}

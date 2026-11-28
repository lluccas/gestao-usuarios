package br.com.gestaousuarios.dominio.usuario.controller;

import br.com.gestaousuarios.dominio.usuario.dto.UsuarioAtualizacaoDTO;
import br.com.gestaousuarios.dominio.usuario.model.PerfilUsuario;
import br.com.gestaousuarios.dominio.usuario.service.UsuarioService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import br.com.gestaousuarios.dominio.usuario.dto.UsuarioRequestDTO;
import br.com.gestaousuarios.dominio.usuario.dto.UsuarioResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import br.com.gestaousuarios.dominio.usuario.dto.MeuPerfilAtualizacaoDTO;


import java.util.UUID;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UsuarioResponseDTO> buscarUsuarioAutenticado(
            Authentication authentication) {

        UsuarioResponseDTO usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        return ResponseEntity.ok(usuario);
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UsuarioResponseDTO> atualizarMeuPerfil(
            /*O endpoint /me não recebe ID. Isso é importante porque o backend identifica
                o usuário pela autenticação, evitando que alguém tente atualizar a conta de outra pessoa.*/
            @Valid @RequestBody MeuPerfilAtualizacaoDTO dados) {

        UsuarioResponseDTO usuario =
                usuarioService.atualizarMeuPerfil(dados);

        return ResponseEntity.ok(usuario);
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> cadastrar(
            @Valid @RequestBody UsuarioRequestDTO dados) {

        UsuarioResponseDTO usuario = usuarioService.cadastrar(dados);

        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@autorizacaoService.usuarioTemAcesso(#id)")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(
            @PathVariable UUID id) {

        UsuarioResponseDTO usuario = usuarioService.buscarPorId(id);

        return ResponseEntity.ok(usuario);
    }


    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UsuarioResponseDTO>> listar(
            Pageable pageable,
            @RequestParam(required = false) PerfilUsuario perfil) {

        Page<UsuarioResponseDTO> usuarios =
                usuarioService.listar(pageable, perfil);

        return ResponseEntity.ok(usuarios);
    }


    @PutMapping("/{id}")
    @PreAuthorize("@autorizacaoService.usuarioTemAcesso(#id)")
    public ResponseEntity<UsuarioResponseDTO> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody UsuarioAtualizacaoDTO dados) {

        UsuarioResponseDTO usuario = usuarioService.atualizar(id, dados);

        return ResponseEntity.ok(usuario);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@autorizacaoService.usuarioTemAcesso(#id)")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {

        usuarioService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
package br.com.gestaousuarios.dominio.endereco.controller;

import br.com.gestaousuarios.dominio.endereco.dto.EnderecoRequestDTO;
import br.com.gestaousuarios.dominio.endereco.dto.EnderecoResponseDTO;
import br.com.gestaousuarios.dominio.endereco.service.EnderecoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api")
public class EnderecoController {

    private final EnderecoService enderecoService;

    public EnderecoController(EnderecoService enderecoService) {
        this.enderecoService = enderecoService;
    }

    @PostMapping("/usuarios/{usuarioId}/enderecos")
    @PreAuthorize("@autorizacaoService.usuarioTemAcesso(#usuarioId)")
    public ResponseEntity<EnderecoResponseDTO> cadastrar(
            @PathVariable UUID usuarioId,
            @Valid @RequestBody EnderecoRequestDTO dados) {

        EnderecoResponseDTO endereco =
                enderecoService.cadastrar(usuarioId, dados);

        return ResponseEntity.status(HttpStatus.CREATED).body(endereco);
    }

    @GetMapping("/usuarios/{usuarioId}/enderecos")
    @PreAuthorize("@autorizacaoService.usuarioTemAcesso(#usuarioId)")
    public ResponseEntity<List<EnderecoResponseDTO>> listarPorUsuario(
            @PathVariable UUID usuarioId) {

        List<EnderecoResponseDTO> enderecos =
                enderecoService.listarPorUsuario(usuarioId);

        return ResponseEntity.ok(enderecos);
    }

    @GetMapping("/enderecos/{id}")
    @PreAuthorize("@autorizacaoService.enderecoTemAcesso(#id)")
    public ResponseEntity<EnderecoResponseDTO> buscarPorId(
            @PathVariable UUID id) {

        EnderecoResponseDTO endereco = enderecoService.buscarPorId(id);

        return ResponseEntity.ok(endereco);
    }

    @PutMapping("/enderecos/{id}")
    @PreAuthorize("@autorizacaoService.enderecoTemAcesso(#id)")
    public ResponseEntity<EnderecoResponseDTO> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody EnderecoRequestDTO dados) {

        EnderecoResponseDTO endereco = enderecoService.atualizar(id, dados);

        return ResponseEntity.ok(endereco);
    }

    @DeleteMapping("/enderecos/{id}")
    @PreAuthorize("@autorizacaoService.enderecoTemAcesso(#id)")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {

        enderecoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
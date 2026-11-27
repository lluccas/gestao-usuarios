package br.com.gestaousuarios.dominio.auth.controller;

import br.com.gestaousuarios.dominio.auth.dto.LoginRequestDTO;
import br.com.gestaousuarios.dominio.auth.dto.LoginResponseDTO;
import br.com.gestaousuarios.dominio.auth.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO dados
    ) {
        return ResponseEntity.ok(authService.autenticar(dados));
    }
}
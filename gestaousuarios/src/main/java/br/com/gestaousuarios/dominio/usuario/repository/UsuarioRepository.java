
package br.com.gestaousuarios.dominio.usuario.repository;

import br.com.gestaousuarios.dominio.usuario.model.PerfilUsuario;
import br.com.gestaousuarios.dominio.usuario.model.UsuarioEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<UsuarioEntity, UUID> {

    Optional<UsuarioEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, UUID id);

    long countByPerfil(PerfilUsuario perfil);

    Page<UsuarioEntity> findByPerfil(PerfilUsuario perfil, Pageable pageable);
}

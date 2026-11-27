package br.com.gestaousuarios.dominio.endereco.repository;

import br.com.gestaousuarios.dominio.endereco.model.EnderecoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EnderecoRepository extends JpaRepository<EnderecoEntity, UUID> {

    List<EnderecoEntity> findByUsuarioId(UUID usuarioId);

}

package br.com.gestaousuarios.dominio.usuario.mapper;

import br.com.gestaousuarios.dominio.usuario.dto.UsuarioResponseDTO;
import br.com.gestaousuarios.dominio.usuario.dto.UsuarioResumoDTO;
import br.com.gestaousuarios.dominio.usuario.model.UsuarioEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioResponseDTO toResponseDTO(UsuarioEntity usuario);

    UsuarioResumoDTO toResumoDTO(UsuarioEntity usuario);
}

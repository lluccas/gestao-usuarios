package br.com.gestaousuarios.dominio.endereco.mapper;

import br.com.gestaousuarios.dominio.endereco.dto.EnderecoResponseDTO;
import br.com.gestaousuarios.dominio.endereco.model.EnderecoEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EnderecoMapper {

    EnderecoResponseDTO toResponseDTO(EnderecoEntity endereco);

}

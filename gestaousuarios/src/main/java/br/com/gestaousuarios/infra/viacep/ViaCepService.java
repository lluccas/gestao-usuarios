package br.com.gestaousuarios.infra.viacep;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class ViaCepService {

    private final ViaCepClient viaCepClient;

    public ViaCepService(ViaCepClient viaCepClient) {
        this.viaCepClient = viaCepClient;
    }

    public ViaCepResponseDTO consultarCep(String cep) {

        String cepLimpo = cep.replaceAll("\\D", "");

        if (cepLimpo.length() != 8) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O CEP deve conter 8 números."
            );
        }

        ViaCepResponseDTO resposta = viaCepClient.consultarCep(cepLimpo);

        if (resposta == null || Boolean.TRUE.equals(resposta.erro())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "CEP não encontrado."
            );
        }

        return resposta;
    }
}
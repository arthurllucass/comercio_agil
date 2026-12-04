package br.com.comercioagil.api.service;

import br.com.comercioagil.api.dto.endereco.response.EnderecoResponseDTO;
import br.com.comercioagil.api.exceptions.BusinessException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import br.com.comercioagil.api.integration.ViaCepClient;
import br.com.comercioagil.api.integration.ViaCepResponse;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class EnderecoService {

    private static final Pattern FORMATO_CEP = Pattern.compile("\\d{5}-?\\d{3}");

    private final ViaCepClient viaCepClient;

    public EnderecoService(ViaCepClient viaCepClient) {
        this.viaCepClient = viaCepClient;
    }

    public EnderecoResponseDTO findByCep(String cep) {
        if (!FORMATO_CEP.matcher(cep).matches()) {
            throw new BusinessException("CEP inválido. Informe um CEP válido com 8 dígitos");
        }

        String cepSemPontuacao = cep.replace("-", "");

        ViaCepResponse resposta = viaCepClient.findByCep(cepSemPontuacao);

        if (Boolean.TRUE.equals(resposta.erro())) {
            throw new ResourceNotFoundException("CEP não encontrado");
        }

        return new EnderecoResponseDTO(
                cepSemPontuacao,
                valorOuNulo(resposta.logradouro()),
                valorOuNulo(resposta.bairro()),
                valorOuNulo(resposta.localidade()),
                valorOuNulo(resposta.uf()));
    }

    private String valorOuNulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}

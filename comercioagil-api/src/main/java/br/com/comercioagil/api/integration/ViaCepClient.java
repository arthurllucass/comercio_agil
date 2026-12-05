package br.com.comercioagil.api.integration;

import br.com.comercioagil.api.exceptions.ExternalServiceUnavailableException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ViaCepClient {

    private static final String SERVICO_INDISPONIVEL = "Serviço de consulta de CEP indisponível";

    private final RestClient restClient;

    public ViaCepClient(@Qualifier("viaCepRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public ViaCepResponse findByCep(String cep) {
        ViaCepResponse resposta;

        try {
            resposta = restClient.get().uri("/{cep}/json/", cep).retrieve().body(ViaCepResponse.class);
        } catch (RestClientException erro) {
            throw new ExternalServiceUnavailableException(SERVICO_INDISPONIVEL);
        }

        if (resposta == null) {
            throw new ExternalServiceUnavailableException(SERVICO_INDISPONIVEL);
        }

        return resposta;
    }
}

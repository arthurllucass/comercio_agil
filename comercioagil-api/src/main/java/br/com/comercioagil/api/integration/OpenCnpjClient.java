package br.com.comercioagil.api.integration;

import br.com.comercioagil.api.exceptions.ExternalServiceUnavailableException;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OpenCnpjClient {

    private static final String SERVICO_INDISPONIVEL = "Serviço de consulta de CNPJ indisponível";

    private final RestClient restClient;

    public OpenCnpjClient(@Qualifier("openCnpjRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public Optional<OpenCnpjResponse> findByCnpj(String cnpj) {
        OpenCnpjResponse resposta;

        try {
            resposta = restClient.get().uri("/{cnpj}", cnpj).retrieve().body(OpenCnpjResponse.class);
        } catch (HttpClientErrorException.NotFound erro) {
            return Optional.empty();
        } catch (RestClientException erro) {
            throw new ExternalServiceUnavailableException(SERVICO_INDISPONIVEL);
        }

        if (resposta == null) {
            throw new ExternalServiceUnavailableException(SERVICO_INDISPONIVEL);
        }

        return Optional.of(resposta);
    }
}

package br.com.comercioagil.api.integration;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class OpenCnpjClient {

    private final RestClient restClient;

    public OpenCnpjClient(@Qualifier("openCnpjRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public Optional<OpenCnpjResponse> findByCnpj(String cnpj) {
        try {
            return Optional.of(restClient.get().uri("/{cnpj}", cnpj).retrieve().body(OpenCnpjResponse.class));
        } catch (HttpClientErrorException.NotFound erro) {
            return Optional.empty();
        }
    }
}

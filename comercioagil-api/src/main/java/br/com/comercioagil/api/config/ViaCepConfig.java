package br.com.comercioagil.api.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ViaCepConfig {

    @Value("${app.integration.viacep.base-url}")
    private String baseUrl;

    @Value("${app.integration.viacep.connect-timeout}")
    private Duration connectTimeout;

    @Value("${app.integration.viacep.read-timeout}")
    private Duration readTimeout;

    @Bean
    public RestClient viaCepRestClient(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);

        return builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
    }
}

package edu.dev.portfolioservice.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Value("${meridian.services.investor.base-url}")
    private String investorBaseUrl;

    @Value("${meridian.services.market.base-url}")
    private String marketBaseUrl;

    @Value("${meridian.http.connect-timeout}")
    private Duration connectTimeout;

    @Value("${meridian.http.read-timeout}")
    private Duration readTimeout;

    @Bean("investorRestClient")
    public RestClient investorRestClient() {

        return RestClient.builder()
                .baseUrl(investorBaseUrl)
                .requestFactory(createRequestFactory())
                .build();
    }

    @Bean("marketRestClient")
    public RestClient marketRestClient() {

        return RestClient.builder()
                .baseUrl(marketBaseUrl)
                .requestFactory(createRequestFactory())
                .build();
    }

    private JdkClientHttpRequestFactory createRequestFactory() {

        var httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();

        var factory = new JdkClientHttpRequestFactory(httpClient);

        factory.setReadTimeout(readTimeout);

        return factory;
    }
}
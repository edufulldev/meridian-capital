package edu.dev.orderservice.infrastructure.config;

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

    @Value("${meridian.services.portfolio.base-url}")
    private String portfolioBaseUrl;

    @Value("${meridian.http.connect-timeout}")
    private Duration connectTimeout;

    @Value("${meridian.http.read-timeout}")
    private Duration readTimeout;

    @Bean("investorRestClient")
    public RestClient investorRestClient() {
        return createRestClient(investorBaseUrl);
    }

    @Bean("portfolioRestClient")
    public RestClient portfolioRestClient() {

        return createRestClient(portfolioBaseUrl);
    }
    @Bean("marketRestClient")
    public RestClient marketRestClient() {
        return createRestClient(marketBaseUrl);
    }

    private RestClient createRestClient(String baseUrl) {

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(createRequestFactory())
                .build();
    }

    private JdkClientHttpRequestFactory createRequestFactory() {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();

        var factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(readTimeout);

        return factory;
    }
}

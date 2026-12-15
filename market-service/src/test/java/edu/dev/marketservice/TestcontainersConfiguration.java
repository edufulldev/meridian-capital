package edu.dev.marketservice;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.oracle.OracleContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    public OracleContainer oracleContainer() {

        return new OracleContainer(
                "gvenzl/oracle-free:23-slim"
        )
                .withUsername("market_user")
                .withPassword("MarketTest2026");
    }

    @Bean
    @ServiceConnection(name = "redis")
    public GenericContainer<?> redisContainer() {

        return new GenericContainer<>(
                DockerImageName.parse("redis:7.4-alpine")
        )
                .withExposedPorts(6379);
    }
}
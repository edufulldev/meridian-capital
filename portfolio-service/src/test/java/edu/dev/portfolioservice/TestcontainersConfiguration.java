package edu.dev.portfolioservice;


import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.oracle.OracleContainer;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    public OracleContainer oracleContainer() {

        return new OracleContainer(
                "gvenzl/oracle-free:23-slim"
        )
                .withUsername("portfolio_user")
                .withPassword("PortfolioTest2026");
    }
}
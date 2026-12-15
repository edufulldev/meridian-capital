package edu.dev.marketservice;

import org.springframework.boot.SpringApplication;

public class TestMarketServiceApplication {

    public static void main(String[] args) {
        SpringApplication.from(MarketServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}

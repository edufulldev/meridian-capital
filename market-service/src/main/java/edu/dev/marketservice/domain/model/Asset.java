package edu.dev.marketservice.domain.model;

import edu.dev.marketservice.domain.enums.AssetType;
import edu.dev.marketservice.domain.enums.Currency;
import edu.dev.marketservice.domain.exception.InvalidAssetException;
import edu.dev.marketservice.domain.exception.InvalidAssetStatusException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.UUID;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Asset {

    private UUID id;
    private String ticker;
    private String name;
    private AssetType assetType;
    private String exchange;
    private Currency currency;
    private boolean active;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static Asset create(
            String ticker,
            String name,
            AssetType assetType,
            String exchange,
            Currency currency) {

        validate(ticker, name, assetType, exchange, currency);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        return new Asset(
                UUID.randomUUID(),
                normalize(ticker),
                name.trim(),
                assetType,
                normalize(exchange),
                currency,
                true,
                now,
                now
        );

    }

    public static Asset restore(
            UUID id,
            String ticker,
            String name,
            AssetType assetType,
            String exchange,
            Currency currency,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {

        return new Asset(
                id,
                ticker,
                name,
                assetType,
                exchange,
                currency,
                active,
                createdAt,
                updatedAt
        );
    }

    public void update(
            String name,
            AssetType assetType,
            String exchange,
            Currency currency) {

        validate(ticker, name, assetType, exchange, currency);

        this.name = name.trim();
        this.assetType = assetType;
        this.exchange = normalize(exchange);
        this.currency = currency;
        this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void activate() {

        if (active) {
            throw new InvalidAssetStatusException("O ativo já está ativo");
        }
        this.active = true;
        this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void deactivate() {

        if (!active) {
            throw new InvalidAssetStatusException("O ativo já está inativo");
        }
        this.active = false;
        this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public boolean canBeTraded() {
        return active;
    }

    private static void validate(
            String ticker,
            String name,
            AssetType assetType,
            String exchange,
            Currency currency) {

        if (ticker == null || ticker.isBlank()
                || ticker.trim().length() > 20) {
            throw new InvalidAssetException("Ticker inválido");
        }
        if (!normalize(ticker).matches("[A-Z0-9._-]+")) {
            throw new InvalidAssetException("Ticker contém caracteres inválidos");
        }
        if (name == null || name.isBlank()
                || name.trim().length() > 150) {
            throw new InvalidAssetException("Nome do ativo inválido");
        }
        if (assetType == null) {
            throw new InvalidAssetException("Tipo do ativo é obrigatório");
        }

        if (exchange == null || exchange.isBlank()
                || exchange.trim().length() > 30) {
            throw new InvalidAssetException("Bolsa de negociação inválida");
        }
        if (currency == null) {
            throw new InvalidAssetException("Moeda é obrigatória");
        }
    }

    private static String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }
}

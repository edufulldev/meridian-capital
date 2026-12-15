package edu.dev.marketservice.domain.model;

import edu.dev.marketservice.domain.enums.AssetType;
import edu.dev.marketservice.domain.enums.Currency;
import edu.dev.marketservice.domain.exception.InvalidAssetException;
import edu.dev.marketservice.domain.exception.InvalidAssetStatusException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;


class AssetTest {

    private Asset createAsset() {
        return Asset.create(
                "PETR4",
                "Petrobras",
                AssetType.STOCK,
                "B3",
                Currency.BRL
        );
    }

    @Test
    void shouldCreateAssetSuccessfully() {

        Asset asset = createAsset();

        assertThat(asset.getId()).isNotNull();
        assertThat(asset.getTicker()).isEqualTo("PETR4");
        assertThat(asset.getName()).isEqualTo("Petrobras");
        assertThat(asset.getAssetType()).isEqualTo(AssetType.STOCK);
        assertThat(asset.getExchange()).isEqualTo("B3");
        assertThat(asset.getCurrency()).isEqualTo(Currency.BRL);
        assertThat(asset.isActive()).isTrue();
        assertThat(asset.getCreatedAt()).isNotNull();
        assertThat(asset.getUpdatedAt()).isNotNull();
    }
    @Test
    void shouldNormalizeTickerAndExchange() {

        Asset asset = Asset.create(
                " petr4 ",
                " Petrobras ",
                AssetType.STOCK,
                " b3 ",
                Currency.BRL
        );
        assertThat(asset.getTicker()).isEqualTo("PETR4");
        assertThat(asset.getExchange()).isEqualTo("B3");
        assertThat(asset.getName()).isEqualTo("Petrobras");
    }

    @Test
    void shouldRejectEmptyTicker() {

        assertThatThrownBy(() -> Asset.create(
                "",
                "Petrobras",
                AssetType.STOCK,
                "B3",
                Currency.BRL
        )).isInstanceOf(InvalidAssetException.class);
    }

    @Test
    void shouldRejectInvalidTicker() {

        assertThatThrownBy(() -> Asset.create(
                "PETR@4",
                "Petrobras",
                AssetType.STOCK,
                "B3",
                Currency.BRL
        )).isInstanceOf(InvalidAssetException.class);
    }

    @Test
    void shouldRejectEmptyName() {

        assertThatThrownBy(() -> Asset.create(
                "PETR4",
                "",
                AssetType.STOCK,
                "B3",
                Currency.BRL
        )).isInstanceOf(InvalidAssetException.class);
    }

    @Test
    void shouldRejectNullAssetType() {

        assertThatThrownBy(() -> Asset.create(
                "PETR4",
                "Petrobras",
                null,
                "B3",
                Currency.BRL
        )).isInstanceOf(InvalidAssetException.class);
    }
    @Test
    void shouldRejectEmptyExchange() {

        assertThatThrownBy(() -> Asset.create(
                "PETR4",
                "Petrobras",
                AssetType.STOCK,
                "",
                Currency.BRL
        )).isInstanceOf(InvalidAssetException.class);
    }

    @Test
    void shouldRejectNullCurrency() {

        assertThatThrownBy(() -> Asset.create(
                "PETR4",
                "Petrobras",
                AssetType.STOCK,
                "B3",
                null
        )).isInstanceOf(InvalidAssetException.class);
    }

    @Test
    void shouldUpdateAsset() {

        Asset asset = createAsset();

        asset.update(
                "Petrobras PN",
                AssetType.STOCK,
                "B3",
                Currency.BRL
        );

        assertThat(asset.getName()).isEqualTo("Petrobras PN");
        assertThat(asset.getTicker()).isEqualTo("PETR4");
    }

    @Test
    void shouldDeactivateAsset() {

        Asset asset = createAsset();
        asset.deactivate();

        assertThat(asset.isActive()).isFalse();
        assertThat(asset.canBeTraded()).isFalse();
    }
    @Test
    void shouldActivateAsset() {

        Asset asset = createAsset();

        asset.deactivate();
        asset.activate();

        assertThat(asset.isActive()).isTrue();
        assertThat(asset.canBeTraded()).isTrue();
    }

    @Test
    void shouldRejectActivationOfActiveAsset() {

        Asset asset = createAsset();

        assertThatThrownBy(asset::activate)
                .isInstanceOf(InvalidAssetStatusException.class);
    }

    @Test
    void shouldRejectDeactivationOfInactiveAsset() {

        Asset asset = createAsset();

        asset.deactivate();

        assertThatThrownBy(asset::deactivate)
                .isInstanceOf(InvalidAssetStatusException.class);
    }
}
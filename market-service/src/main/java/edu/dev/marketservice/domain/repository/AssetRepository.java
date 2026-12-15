package edu.dev.marketservice.domain.repository;

import edu.dev.marketservice.domain.enums.AssetType;
import edu.dev.marketservice.domain.model.Asset;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssetRepository {

    Asset save(Asset asset);

    Optional<Asset> findById(UUID id);
    Optional<Asset> findByTicker(String ticker);

    List<Asset> findAll();
    List<Asset> findByAssetType(AssetType assetType);
    List<Asset> findByActive(boolean active);
    List<Asset> findByNameContaining(String name);

    boolean existsByTicker(String ticker);
}

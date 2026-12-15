package edu.dev.marketservice.infrastructure.persistence.repository;

import edu.dev.marketservice.domain.enums.AssetType;
import edu.dev.marketservice.infrastructure.persistence.entity.AssetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetJpaRepository extends JpaRepository<AssetEntity, String> {

    Optional<AssetEntity> findByTicker(String ticker);

    List<AssetEntity> findByAssetType(AssetType assetType);
    List<AssetEntity> findByActive(boolean active);
    List<AssetEntity> findByNameContainingIgnoreCase(String name);

    boolean existsByTicker(String ticker);
}

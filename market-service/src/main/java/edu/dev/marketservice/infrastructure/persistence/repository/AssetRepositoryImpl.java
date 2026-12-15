package edu.dev.marketservice.infrastructure.persistence.repository;

import edu.dev.marketservice.domain.enums.AssetType;
import edu.dev.marketservice.domain.model.Asset;
import edu.dev.marketservice.domain.repository.AssetRepository;
import edu.dev.marketservice.infrastructure.persistence.mapper.AssetPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class AssetRepositoryImpl implements AssetRepository {

    private final AssetJpaRepository jpaRepository;
    private final AssetPersistenceMapper mapper;

    @Override
    public Asset save(Asset asset) {

        return mapper.toDomain(jpaRepository.save(mapper.toEntity(asset)));
    }

    @Override
    public Optional<Asset> findById(UUID id) {

        return jpaRepository.findById(id.toString()).map(mapper::toDomain);
    }

    @Override
    public Optional<Asset> findByTicker(String ticker) {

        return jpaRepository.findByTicker(ticker)
                .map(mapper::toDomain);
    }

    @Override
    public List<Asset> findAll() {

        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Asset> findByAssetType(AssetType assetType) {

        return jpaRepository.findByAssetType(assetType)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Asset> findByActive(boolean active) {

        return jpaRepository.findByActive(active)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Asset> findByNameContaining(String name) {

        return jpaRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByTicker(String ticker) {

        return jpaRepository.existsByTicker(ticker);
    }
}

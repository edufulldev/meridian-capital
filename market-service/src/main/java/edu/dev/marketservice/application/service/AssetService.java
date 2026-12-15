package edu.dev.marketservice.application.service;

import edu.dev.marketservice.application.dto.request.CreateAssetRequest;
import edu.dev.marketservice.application.dto.request.UpdateAssetRequest;
import edu.dev.marketservice.application.dto.response.AssetResponse;
import edu.dev.marketservice.application.mapper.AssetMapper;
import edu.dev.marketservice.domain.enums.AssetType;
import edu.dev.marketservice.domain.exception.AssetNotFoundException;
import edu.dev.marketservice.domain.exception.DuplicateAssetException;
import edu.dev.marketservice.domain.model.Asset;
import edu.dev.marketservice.domain.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssetService {

    private final AssetRepository repository;
    private final AssetMapper mapper;

    @Transactional
    public AssetResponse create(CreateAssetRequest request) {

        Asset asset = Asset.create(
                request.ticker(),
                request.name(),
                request.assetType(),
                request.exchange(),
                request.currency()
        );

        if (repository.existsByTicker(asset.getTicker())) {
            throw new DuplicateAssetException(asset.getTicker());
        }

        return mapper.toResponse(repository.save(asset));
    }

    public AssetResponse findById(UUID id) {

        return mapper.toResponse(findAsset(id));
    }

    public AssetResponse findByTicker(String ticker) {

        String normalizedTicker = ticker.trim()
                .toUpperCase(Locale.ROOT);

        return repository.findByTicker(normalizedTicker)
                .map(mapper::toResponse)
                .orElseThrow(() -> new AssetNotFoundException(normalizedTicker));
    }

    public List<AssetResponse> findAll() {

        return mapper.toResponseList(repository.findAll());
    }

    public List<AssetResponse> findByAssetType(
            AssetType assetType) {

        return mapper.toResponseList(repository.findByAssetType(assetType));
    }

    public List<AssetResponse> findByActive(boolean active) {

        return mapper.toResponseList(repository.findByActive(active));
    }

    public List<AssetResponse> searchByName(String name) {

        return mapper.toResponseList(
                repository.findByNameContaining(name.trim()));
    }

    @Transactional
    public AssetResponse update(UUID id, UpdateAssetRequest request) {

        Asset asset = findAsset(id);

        asset.update(
                request.name(),
                request.assetType(),
                request.exchange(),
                request.currency()
        );

        return mapper.toResponse(repository.save(asset));
    }

    @Transactional
    public AssetResponse activate(UUID id) {

        Asset asset = findAsset(id);
        asset.activate();

        return mapper.toResponse(repository.save(asset));
    }

    @Transactional
    public AssetResponse deactivate(UUID id) {

        Asset asset = findAsset(id);
        asset.deactivate();

        return mapper.toResponse(repository.save(asset));
    }

    private Asset findAsset(UUID id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new AssetNotFoundException(id.toString()));
    }

}

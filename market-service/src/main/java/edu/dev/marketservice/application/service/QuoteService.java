package edu.dev.marketservice.application.service;


import edu.dev.marketservice.application.dto.request.CreateQuoteRequest;
import edu.dev.marketservice.application.dto.response.QuoteResponse;
import edu.dev.marketservice.application.dto.response.QuoteVariationResponse;
import edu.dev.marketservice.application.mapper.QuoteMapper;
import edu.dev.marketservice.domain.exception.*;
import edu.dev.marketservice.domain.model.Asset;
import edu.dev.marketservice.domain.model.Quote;
import edu.dev.marketservice.domain.repository.AssetRepository;
import edu.dev.marketservice.domain.repository.QuoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuoteService {

    private final QuoteRepository quoteRepository;
    private final AssetRepository assetRepository;
    private final QuoteMapper mapper;
    private final CacheManager cacheManager;

    @Transactional
    public QuoteResponse create(CreateQuoteRequest request) {

        Asset asset = findAsset(request.assetId());

        if (!asset.canBeTraded()) {
            throw new InvalidAssetStatusException(
                    "Não é possível registrar cotação para um ativo inativo"
            );
        }

        Quote quote = Quote.create(
                asset.getId(),
                request.price(),
                request.quotedAt()
        );

        if (quoteRepository.existsByAssetIdAndQuotedAt(
                quote.getAssetId(),
                quote.getQuotedAt())) {

            throw new DuplicateQuoteException(
                    "Já existe uma cotação para esse ativo e horário"
            );
        }

        Quote savedQuote = quoteRepository.save(quote);

        evictLatestQuoteCache(asset.getTicker());

        return mapper.toResponse(savedQuote);
    }

    public QuoteResponse findById(UUID id) {

        return quoteRepository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() ->
                        new QuoteNotFoundException(id.toString()));
    }

    @Cacheable(cacheNames = "latest-quotes", key = "#ticker.trim().toUpperCase(T(java.util.Locale).ROOT)")
    public QuoteResponse findLatestByTicker(String ticker) {

        Asset asset = findAssetByTicker(ticker);

        return quoteRepository
                .findLatestByAssetId(asset.getId())
                .map(mapper::toResponse)
                .orElseThrow(() ->
                        new QuoteNotFoundException(asset.getTicker()));
    }

    public List<QuoteResponse> findHistory(UUID assetId) {

        findAsset(assetId);

        return mapper.toResponseList(
                quoteRepository.findByAssetId(assetId));
    }

    public List<QuoteResponse> findByPeriod(UUID assetId, OffsetDateTime start, OffsetDateTime end) {

        findAsset(assetId);

        if (start == null || end == null || start.isAfter(end)) {
            throw new InvalidQuoteException(
                    "Período de consulta inválido");
        }
        return mapper.toResponseList(
                quoteRepository.findByAssetIdAndPeriod(
                        assetId,
                        start,
                        end
                )
        );
    }

    public QuoteVariationResponse calculateVariation(String ticker) {

        Asset asset = findAssetByTicker(ticker);

        List<Quote> quotes = quoteRepository.findByAssetId(asset.getId());

        if (quotes.size() < 2) {
            throw new InvalidQuoteException(
                    "São necessárias pelo menos duas cotações");
        }
        Quote current = quotes.get(0);
        Quote previous = quotes.get(1);

        return new QuoteVariationResponse(
                asset.getId(),
                asset.getTicker(),
                previous.getPrice(),
                current.getPrice(),
                current.calculatePercentageChange(
                        previous.getPrice()
                ),
                previous.getQuotedAt(),
                current.getQuotedAt()
        );
    }

    private Asset findAsset(UUID id) {

        return assetRepository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id.toString()));
    }
    private Asset findAssetByTicker(String ticker) {

        String normalizedTicker = ticker.trim().toUpperCase(Locale.ROOT);

        return assetRepository.findByTicker(normalizedTicker)
                .orElseThrow(() -> new AssetNotFoundException(normalizedTicker));
    }

    private void evictLatestQuoteCache(String ticker) {

        var cache = cacheManager.getCache("latest-quotes");

        if (cache != null) {
            cache.evict(
                    ticker.trim().toUpperCase(Locale.ROOT)
            );
        }
    }
}

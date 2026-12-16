package edu.dev.portfolioservice.application.service;

import edu.dev.portfolioservice.application.dto.response.PortfolioSummaryResponse;
import edu.dev.portfolioservice.application.dto.response.PositionValuationResponse;
import edu.dev.portfolioservice.application.port.MarketGateway;
import edu.dev.portfolioservice.domain.exception.ConflictException;
import edu.dev.portfolioservice.domain.model.Position;
import edu.dev.portfolioservice.domain.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PortfolioValuationService {

    private final PortfolioService portfolioService;
    private final PositionRepository positionRepository;
    private final MarketGateway marketGateway;

    public PortfolioSummaryResponse calculateSummary(UUID portfolioId) {

        var portfolio = portfolioService.getPortfolio(portfolioId);
        var positions = positionRepository
                .findActivePositionsByPortfolioId(portfolioId)
                .stream()
                .map(this::calculateValuation)
                .toList();
        var totalInvestedValue = positions.stream()
                .map(PositionValuationResponse::investedValue)
                .reduce(BigDecimal.valueOf(0, 2), BigDecimal::add);

        var totalMarketValue = positions.stream()
                .map(PositionValuationResponse::marketValue)
                .reduce(BigDecimal.valueOf(0, 2), BigDecimal::add);

        var totalProfitLoss = totalMarketValue
                .subtract(totalInvestedValue);

        var totalProfitLossPercentage = calculatePercentage(
                totalProfitLoss,
                totalInvestedValue
        );

        var totalEquity = portfolio.getTotalBalance()
                .add(totalMarketValue);

        return new PortfolioSummaryResponse(
                portfolio.getId(),
                portfolio.getInvestorId(),
                portfolio.getCurrency(),
                portfolio.getAvailableBalance(),
                portfolio.getReservedBalance(),
                portfolio.getTotalBalance(),
                totalInvestedValue,
                totalMarketValue,
                totalProfitLoss,
                totalProfitLossPercentage,
                totalEquity,
                positions.size(),
                positions,
                OffsetDateTime.now(ZoneOffset.UTC)
        );

    }

    private PositionValuationResponse calculateValuation(Position position) {

        var quote = marketGateway.findLatestQuote(position.getTicker());

        if (!position.getAssetId().equals(quote.assetId())) {
            throw new ConflictException(
                    "Cotação incompatível com o ativo da posição");
        }

        var currentPrice = quote.price();

        return new PositionValuationResponse(
                position.getId(),
                position.getAssetId(),
                position.getTicker(),
                position.getQuantity(),
                position.getAveragePrice(),
                currentPrice,
                position.getInvestedValue(),
                position.calculateMarketValue(currentPrice),
                position.calculateProfitLoss(currentPrice),
                position.calculateProfitLossPercentage(currentPrice),
                quote.quotedAt()
        );
    }

    private BigDecimal calculatePercentage(
            BigDecimal profit,
            BigDecimal invested
    ) {
        if (invested.signum() == 0) {
            return BigDecimal.valueOf(0, 4);
        }

        return profit
                .multiply(BigDecimal.valueOf(100))
                .divide(invested, 4, RoundingMode.HALF_UP);
    }
}

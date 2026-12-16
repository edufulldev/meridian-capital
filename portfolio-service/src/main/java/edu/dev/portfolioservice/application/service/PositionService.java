package edu.dev.portfolioservice.application.service;

import edu.dev.portfolioservice.application.dto.request.BuySettlementRequest;
import edu.dev.portfolioservice.application.dto.request.SellSettlementRequest;
import edu.dev.portfolioservice.application.dto.response.PositionResponse;
import edu.dev.portfolioservice.application.mapper.PositionMapper;
import edu.dev.portfolioservice.application.port.MarketGateway;
import edu.dev.portfolioservice.domain.enums.CashTransactionType;
import edu.dev.portfolioservice.domain.exception.ConflictException;
import edu.dev.portfolioservice.domain.exception.ResourceNotFoundException;
import edu.dev.portfolioservice.domain.exception.ValidationException;
import edu.dev.portfolioservice.domain.model.CashTransaction;
import edu.dev.portfolioservice.domain.model.Portfolio;
import edu.dev.portfolioservice.domain.model.Position;
import edu.dev.portfolioservice.domain.repository.CashTransactionRepository;
import edu.dev.portfolioservice.domain.repository.PortfolioRepository;
import edu.dev.portfolioservice.domain.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PositionService {

    private final PortfolioService portfolioService;
    private final PortfolioRepository portfolioRepository;
    private final PositionRepository positionRepository;
    private final CashTransactionRepository transactionRepository;
    private final PositionMapper mapper;
    private final MarketGateway marketGateway;

    @Transactional
    public PositionResponse settleBuy(UUID portfolioId, BuySettlementRequest request) {

        var portfolio = portfolioService.getPortfolio(portfolioId);
        var asset = marketGateway.findAssetById(request.assetId());

        if (!asset.active()) {
            throw new ConflictException("Ativo não está disponível");
        }

        if (!portfolio.getCurrency().name().equals(asset.currency())) {
            throw new ConflictException(
                    "Moeda do ativo incompatível com a carteira");
        }
        var position = positionRepository
                .findByPortfolioIdAndAssetId(portfolioId, request.assetId())
                .orElseGet(() -> Position.create(
                        portfolioId, request.assetId(), asset.ticker()));
        var amount = calculateAmount(request.quantity(), request.price());
        var balanceBefore = portfolio.getAvailableBalance();
        var reservedBefore = portfolio.getReservedBalance();

        portfolio.settleBuy(amount);
        position.buy(request.quantity(), request.price());

        var savedPortfolio = portfolioRepository.save(portfolio);
        var savedPosition = positionRepository.save(position);

        registerTransaction(
                savedPortfolio,
                CashTransactionType.BUY_SETTLEMENT,
                amount,
                balanceBefore,
                reservedBefore,
                request.orderId(),
                "Liquidação de compra: " + position.getTicker()
        );

        return mapper.toResponse(savedPosition);

    }

    @Transactional
    public PositionResponse settleSell(UUID portfolioId, SellSettlementRequest request) {

        var portfolio = portfolioService.getPortfolio(portfolioId);
        var asset = marketGateway.findAssetById(request.assetId());

        if (!portfolio.getCurrency().name().equals(asset.currency())) {
            throw new ConflictException(
                    "Moeda do ativo incompatível com a carteira");
        }

        var position = getPosition(portfolioId, request.assetId());
        var amount = calculateAmount(request.quantity(), request.price());

        var balanceBefore = portfolio.getAvailableBalance();
        var reservedBefore = portfolio.getReservedBalance();

        position.sell(request.quantity());
        portfolio.settleSell(amount);

        var savedPortfolio = portfolioRepository.save(portfolio);
        var savedPosition = positionRepository.save(position);

        registerTransaction(
                savedPortfolio,
                CashTransactionType.SELL_SETTLEMENT,
                amount,
                balanceBefore,
                reservedBefore,
                request.orderId(),
                "Liquidação de venda: " + position.getTicker()
        );
        return mapper.toResponse(savedPosition);
    }

    public PositionResponse findById(UUID id) {

        var position = positionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Posição não encontrada: " + id));

        return mapper.toResponse(position);
    }

    public List<PositionResponse> findByPortfolioId(UUID portfolioId) {
        portfolioService.getPortfolio(portfolioId);

        return mapper.toResponseList(positionRepository.findByPortfolioId(portfolioId));
    }

    public List<PositionResponse> findActivePositions(UUID portfolioId) {
        portfolioService.getPortfolio(portfolioId);

        return mapper.toResponseList(positionRepository
                .findActivePositionsByPortfolioId(portfolioId)
        );
    }

    public PositionResponse findByPortfolioAndAsset(UUID portfolioId, UUID assetId) {

        return mapper.toResponse(getPosition(portfolioId, assetId));
    }

    public List<PositionResponse> findByAssetId(UUID assetId) {

        return mapper.toResponseList(positionRepository.findByAssetId(assetId));
    }

    private Position getPosition(UUID portfolioId, UUID assetId) {
        return positionRepository
                .findByPortfolioIdAndAssetId(portfolioId, assetId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Posição não encontrada para o ativo: "
                                + assetId));
    }

    private BigDecimal calculateAmount(BigDecimal quantity, BigDecimal price) {

        if (quantity == null || quantity.signum() <= 0
                || price == null || price.signum() <= 0) {

            throw new ValidationException("Quantidade e preço devem ser maiores que zero");
        }
        var amount = quantity.multiply(price).setScale(2, RoundingMode.HALF_UP);

        if (amount.signum() <= 0 || amount.precision() > 19) {
            throw new ValidationException("Valor da liquidação fora dos limites permitidos");
        }

        return amount;
    }

    private void registerTransaction(
            Portfolio portfolio,
            CashTransactionType type,
            BigDecimal amount,
            BigDecimal balanceBefore,
            BigDecimal reservedBefore,
            UUID orderId,
            String description
    ) {
        var transaction = CashTransaction.create(
                portfolio.getId(),
                type,
                amount,
                balanceBefore,
                portfolio.getAvailableBalance(),
                reservedBefore,
                portfolio.getReservedBalance(),
                orderId,
                description
        );

        transactionRepository.save(transaction);
    }
}

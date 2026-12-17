package edu.dev.orderservice.application.service;

import edu.dev.orderservice.application.dto.request.CreateOrderRequest;
import edu.dev.orderservice.application.port.InvestorGateway;
import edu.dev.orderservice.application.port.MarketGateway;
import edu.dev.orderservice.application.port.PortfolioGateway;
import edu.dev.orderservice.domain.enums.OrderType;
import edu.dev.orderservice.domain.exception.ConflictException;
import edu.dev.orderservice.domain.exception.ResourceNotFoundException;
import edu.dev.orderservice.domain.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

@Service
@RequiredArgsConstructor
public class OrderValidationService {

    private final InvestorGateway investorGateway;
    private final MarketGateway marketGateway;
    private final PortfolioGateway portfolioGateway;

    public Order prepareOrder(CreateOrderRequest request) {

        var investor = investorGateway.findById(request.investorId());

        if (!request.investorId().equals(investor.id())) {
            throw new RestClientException("Investidor retornado não corresponde ao solicitado");
        }

        if (!investor.isActive()) {
            throw new ConflictException("Investidor não está ativo");
        }

        var asset = marketGateway.findAssetById(request.assetId());

        if (!request.assetId().equals(asset.id())) {
            throw new RestClientException("Ativo retornado não corresponde ao solicitado");
        }

        if (!asset.active()) {
            throw new ConflictException("Ativo indisponível para negociação");
        }

        var portfolio = portfolioGateway.findByInvestorId(request.investorId());

        if (!request.investorId().equals(portfolio.investorId())) {
            throw new RestClientException("Carteira não corresponde ao investidor");
        }

        if (!"BRL".equals(asset.currency()) ||
                !asset.currency().equals(portfolio.currency())) {

            throw new ConflictException("Moeda do ativo incompatível com a carteira");
        }
        var quote = marketGateway.findLatestQuote(asset.ticker());

        if (!asset.id().equals(quote.assetId())) {
            throw new RestClientException("Cotação não corresponde ao ativo");
        }

        if (quote.price() == null ||
                quote.price().signum() <= 0 ||
                quote.quotedAt() == null) {

            throw new RestClientException("Cotação inválida retornada pelo Market Service");
        }

        return Order.create(
                investor.id(),
                portfolio.id(),
                asset.id(),
                asset.ticker(),
                request.orderType(),
                request.quantity(),
                quote.price()
        );

    }

    public void validateFinancialResources(Order order) {

        var portfolio = portfolioGateway.findByInvestorId(order.getInvestorId());

        if (!order.getPortfolioId().equals(portfolio.id()) || !order.getInvestorId().equals(portfolio.investorId())) {

            throw new RestClientException("Carteira incompatível com a ordem");
        }
        if (order.getOrderType() == OrderType.BUY) {

            validateBuy(order, portfolio);

        } else {

            validateSell(order);
        }
    }

    private void validateBuy(
            Order order, PortfolioGateway.PortfolioData portfolio) {

        if (!portfolio.hasAvailableBalance(order.getTotalAmount())) {

            throw new ConflictException("Saldo insuficiente para realizar a compra");
        }
    }

    private void validateSell(Order order) {

        PortfolioGateway.PositionData position;

        try {

            position = portfolioGateway.findPosition(
                    order.getPortfolioId(),
                    order.getAssetId());

        } catch (ResourceNotFoundException ex) {

            throw new ConflictException("Investidor não possui posição neste ativo");
        }
        if (!order.getPortfolioId().equals(position.portfolioId()) ||
                !order.getAssetId().equals(position.assetId())) {

            throw new RestClientException("Posição incompatível com a ordem");
        }
        if (!position.hasAvailableQuantity(
                order.getQuantity())) {

            throw new ConflictException("Quantidade insuficiente para realizar a venda");
        }
    }
}

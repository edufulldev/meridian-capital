package edu.dev.portfolioservice.application.service;

import edu.dev.portfolioservice.application.dto.request.CashMovementRequest;
import edu.dev.portfolioservice.application.dto.response.CashTransactionResponse;
import edu.dev.portfolioservice.application.mapper.CashTransactionMapper;
import edu.dev.portfolioservice.domain.enums.CashTransactionType;
import edu.dev.portfolioservice.domain.exception.ResourceNotFoundException;
import edu.dev.portfolioservice.domain.exception.ValidationException;
import edu.dev.portfolioservice.domain.model.CashTransaction;
import edu.dev.portfolioservice.domain.repository.CashTransactionRepository;
import edu.dev.portfolioservice.domain.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CashTransactionService {

    private final PortfolioService portfolioService;
    private final PortfolioRepository portfolioRepository;
    private final CashTransactionRepository transactionRepository;
    private final CashTransactionMapper mapper;

    @Transactional
    public CashTransactionResponse deposit(UUID portfolioId, CashMovementRequest request) {

        return execute(
                portfolioId,
                request,
                CashTransactionType.DEPOSIT
        );
    }

    @Transactional
    public CashTransactionResponse withdraw(UUID portfolioId, CashMovementRequest request) {
        return execute(
                portfolioId,
                request,
                CashTransactionType.WITHDRAWAL
        );
    }

    @Transactional
    public CashTransactionResponse reserve(UUID portfolioId, CashMovementRequest request) {
        return execute(
                portfolioId,
                request,
                CashTransactionType.RESERVATION
        );
    }

    @Transactional
    public CashTransactionResponse release(UUID portfolioId, CashMovementRequest request) {
        return execute(
                portfolioId,
                request,
                CashTransactionType.RELEASE
        );
    }

    public CashTransactionResponse findById(UUID id) {

        var transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Movimentação não encontrada: " + id));

        return mapper.toResponse(transaction);
    }

    public List<CashTransactionResponse> findByPortfolioId(UUID portfolioId) {
        portfolioService.getPortfolio(portfolioId);

        return mapper.toResponseList(transactionRepository.findByPortfolioId(portfolioId));
    }

    public List<CashTransactionResponse> findByType(UUID portfolioId, CashTransactionType type) {
        portfolioService.getPortfolio(portfolioId);

        return mapper.toResponseList(
                transactionRepository.findByPortfolioIdAndTransactionType(portfolioId, type));
    }

    public List<CashTransactionResponse> findByPeriod(UUID portfolioId,
            OffsetDateTime start,
            OffsetDateTime end
    ) {
        if (start == null || end == null || start.isAfter(end)) {
            throw new ValidationException("Período inválido");
        }

        portfolioService.getPortfolio(portfolioId);

        return mapper.toResponseList(
                transactionRepository.findByPortfolioIdAndPeriod(
                        portfolioId,
                        start,
                        end
                )
        );
    }

    public List<CashTransactionResponse> findByReferenceId(UUID referenceId) {
        return mapper.toResponseList(
                transactionRepository.findByReferenceId(referenceId));
    }

    private CashTransactionResponse execute(
            UUID portfolioId,
            CashMovementRequest request,
            CashTransactionType type
    ) {

        var portfolio = portfolioService.getPortfolio(portfolioId);
        var balanceBefore = portfolio.getAvailableBalance();
        var reservedBefore = portfolio.getReservedBalance();

        switch (type) {

            case DEPOSIT -> portfolio.deposit(request.amount());
            case WITHDRAWAL -> portfolio.withdraw(request.amount());
            case RESERVATION -> portfolio.reserve(request.amount());
            case RELEASE -> portfolio.release(request.amount());

            default -> throw new ValidationException(
                    "Tipo de movimentação não suportado");
        }

        var savedPortfolio = portfolioRepository.save(portfolio);
        var transaction = CashTransaction.create(
                portfolioId,
                type,
                request.amount(),
                balanceBefore,
                savedPortfolio.getAvailableBalance(),
                reservedBefore,
                savedPortfolio.getReservedBalance(),
                request.referenceId(),
                request.description()
        );

        var savedTransaction = transactionRepository.save(transaction);

        return mapper.toResponse(savedTransaction);
    }
}

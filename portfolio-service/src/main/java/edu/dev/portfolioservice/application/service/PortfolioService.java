package edu.dev.portfolioservice.application.service;

import edu.dev.portfolioservice.application.dto.request.CreatePortfolioRequest;
import edu.dev.portfolioservice.application.dto.response.PortfolioResponse;
import edu.dev.portfolioservice.application.mapper.PortfolioMapper;
import edu.dev.portfolioservice.application.port.InvestorGateway;
import edu.dev.portfolioservice.domain.exception.ConflictException;
import edu.dev.portfolioservice.domain.exception.ResourceNotFoundException;
import edu.dev.portfolioservice.domain.model.Portfolio;
import edu.dev.portfolioservice.domain.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PortfolioService {

    private final PortfolioRepository repository;
    private final PortfolioMapper mapper;
    private final InvestorGateway investorGateway;

    @Transactional
    public PortfolioResponse create(CreatePortfolioRequest request) {

        if (repository.existsByInvestorId(request.investorId())) {
            throw new ConflictException("Investidor já possui uma carteira");
        }

        var investor = investorGateway.findById(request.investorId());

        if (!investor.isActive()) {
            throw new ConflictException("Investidor não está ativo");
        }

        var portfolio = Portfolio.create(request.investorId());
        var saved = repository.save(portfolio);

        return mapper.toResponse(saved);
    }

    public PortfolioResponse findById(UUID id) {

        return mapper.toResponse(getPortfolio(id));
    }

    public PortfolioResponse findByInvestorId(UUID investorId) {

        var portfolio = repository.findByInvestorId(investorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Carteira não encontrada para o investidor: " + investorId));

        return mapper.toResponse(portfolio);
    }

    public List<PortfolioResponse> findAll() {

        return mapper.toResponseList(repository.findAll());
    }

    public Portfolio getPortfolio(UUID id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Carteira não encontrada: " + id));
    }
}

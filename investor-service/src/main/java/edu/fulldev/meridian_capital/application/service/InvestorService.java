
package edu.fulldev.meridian_capital.application.service;

import edu.fulldev.meridian_capital.application.dto.request.CreateInvestorRequest;
import edu.fulldev.meridian_capital.application.dto.request.UpdateInvestorRequest;
import edu.fulldev.meridian_capital.application.dto.response.InvestorResponse;
import edu.fulldev.meridian_capital.application.mapper.InvestorMapper;
import edu.fulldev.meridian_capital.domain.enums.InvestorStatus;
import edu.fulldev.meridian_capital.domain.enums.RiskProfile;
import edu.fulldev.meridian_capital.domain.exception.DuplicateInvestorException;
import edu.fulldev.meridian_capital.domain.exception.InvestorNotFoundException;
import edu.fulldev.meridian_capital.domain.model.Investor;
import edu.fulldev.meridian_capital.domain.repository.InvestorRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InvestorService {

    private final InvestorRepository repository;
    private final InvestorMapper mapper;

    @Transactional
    public InvestorResponse create(CreateInvestorRequest request) {

        Investor investor = Investor.create(
                request.fullName(),
                request.email(),
                request.document(),
                request.birthDate(),
                request.riskProfile()
        );

        validateDuplicate(investor);

        return mapper.toResponse(repository.save(investor));
    }

    public InvestorResponse findById(UUID id) {
        return mapper.toResponse(findInvestor(id));
    }

    public List<InvestorResponse> findAll() {
        return mapper.toResponseList(repository.findAll());
    }

    public List<InvestorResponse> findByStatus(InvestorStatus status) {
        return mapper.toResponseList(repository.findByStatus(status));
    }

    public List<InvestorResponse> findByRiskProfile(RiskProfile riskProfile) {
        return mapper.toResponseList(
                repository.findByRiskProfile(riskProfile)
        );
    }

    @Transactional
    public InvestorResponse update(UUID id, UpdateInvestorRequest request) {

        Investor investor = findInvestor(id);

        investor.update(
                request.fullName(),
                request.email(),
                request.riskProfile()
        );

        if (repository.existsByEmailAndIdNot(investor.getEmail(), id)) {
            throw new DuplicateInvestorException(
                    "Já existe um investidor com esse e-mail"
            );
        }

        return mapper.toResponse(repository.save(investor));
    }

    @Transactional
    public InvestorResponse activate(UUID id) {

        Investor investor = findInvestor(id);
        investor.activate();

        return mapper.toResponse(repository.save(investor));
    }

    @Transactional
    public InvestorResponse deactivate(UUID id) {

        Investor investor = findInvestor(id);
        investor.deactivate();

        return mapper.toResponse(repository.save(investor));
    }

    @Transactional
    public InvestorResponse block(UUID id) {

        Investor investor = findInvestor(id);
        investor.block();

        return mapper.toResponse(repository.save(investor));
    }

    @Transactional
    public InvestorResponse unblock(UUID id) {

        Investor investor = findInvestor(id);
        investor.unblock();

        return mapper.toResponse(repository.save(investor));
    }

    private Investor findInvestor(UUID id) {

        return repository.findById(id)
                .orElseThrow(() -> new InvestorNotFoundException(id));
    }

    private void validateDuplicate(Investor investor) {

        if (repository.existsByEmail(investor.getEmail())) {
            throw new DuplicateInvestorException(
                    "Já existe um investidor com esse e-mail"
            );
        }

        if (repository.existsByDocument(investor.getDocument())) {
            throw new DuplicateInvestorException(
                    "Já existe um investidor com esse CPF"
            );
        }
    }
}

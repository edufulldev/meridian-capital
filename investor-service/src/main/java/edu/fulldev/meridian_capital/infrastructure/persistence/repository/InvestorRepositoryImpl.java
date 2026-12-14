package edu.fulldev.meridian_capital.infrastructure.persistence.repository;

import edu.fulldev.meridian_capital.domain.enums.InvestorStatus;
import edu.fulldev.meridian_capital.domain.enums.RiskProfile;
import edu.fulldev.meridian_capital.domain.model.Investor;
import edu.fulldev.meridian_capital.domain.repository.InvestorRepository;
import edu.fulldev.meridian_capital.infrastructure.persistence.mapper.InvestorPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class InvestorRepositoryImpl implements InvestorRepository {

    private final InvestorJpaRepository jpaRepository;
    private final InvestorPersistenceMapper mapper;

    @Override
    public Investor save(Investor investor) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(investor)));
    }

    @Override
    public Optional<Investor> findById(UUID id) {
        return jpaRepository.findById(id.toString()).map(mapper::toDomain);
    }

    @Override
    public Optional<Investor> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public Optional<Investor> findByDocument(String document) {
        return jpaRepository.findByDocument(document)
                .map(mapper::toDomain);
    }

    @Override
    public List<Investor> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Investor> findByStatus(InvestorStatus status) {
        return jpaRepository.findByStatus(status)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Investor> findByRiskProfile(RiskProfile riskProfile) {
        return jpaRepository.findByRiskProfile(riskProfile)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByDocument(String document) {
        return jpaRepository.existsByDocument(document);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, UUID id) {
        return jpaRepository.existsByEmailAndIdNot(email, id.toString());
    }
}

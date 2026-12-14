package edu.fulldev.meridian_capital.domain.repository;

import edu.fulldev.meridian_capital.domain.enums.InvestorStatus;
import edu.fulldev.meridian_capital.domain.enums.RiskProfile;
import edu.fulldev.meridian_capital.domain.model.Investor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvestorRepository {

    Investor save(Investor investor);

    Optional<Investor> findById(UUID id);
    Optional<Investor> findByEmail(String email);
    Optional<Investor> findByDocument(String document);

    List<Investor> findAll();
    List<Investor> findByStatus(InvestorStatus status);
    List<Investor> findByRiskProfile(RiskProfile riskProfile);

    boolean existsByEmail(String email);
    boolean existsByDocument(String document);
    boolean existsByEmailAndIdNot(String email, UUID id);
}

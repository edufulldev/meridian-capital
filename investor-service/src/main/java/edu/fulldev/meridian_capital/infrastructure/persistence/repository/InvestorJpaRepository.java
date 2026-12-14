package edu.fulldev.meridian_capital.infrastructure.persistence.repository;

import edu.fulldev.meridian_capital.domain.enums.InvestorStatus;
import edu.fulldev.meridian_capital.domain.enums.RiskProfile;
import edu.fulldev.meridian_capital.infrastructure.persistence.entity.InvestorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvestorJpaRepository extends JpaRepository<InvestorEntity, String> {

    Optional<InvestorEntity> findByEmail(String email);
    Optional<InvestorEntity> findByDocument(String document);

    List<InvestorEntity> findByStatus(InvestorStatus status);
    List<InvestorEntity> findByRiskProfile(RiskProfile riskProfile);

    boolean existsByEmail(String email);
    boolean existsByDocument(String document);
    boolean existsByEmailAndIdNot(String email, String id);
}

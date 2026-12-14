package edu.fulldev.meridian_capital.infrastructure.persistence.entity;

import edu.fulldev.meridian_capital.domain.enums.InvestorStatus;
import edu.fulldev.meridian_capital.domain.enums.RiskProfile;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "INVESTORS")
public class InvestorEntity {

    @Id
    @Column(name = "ID", length = 36, nullable = false)
    private String id;

    @Column(name = "FULL_NAME", length = 150, nullable = false)
    private String fullName;

    @Column(name = "EMAIL", length = 150, nullable = false, unique = true)
    private String email;

    @Column(name = "DOCUMENT", length = 14, nullable = false, unique = true)
    private String document;

    @Column(name = "BIRTH_DATE", nullable = false)
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "RISK_PROFILE", length = 20, nullable = false)
    private RiskProfile riskProfile;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", length = 20, nullable = false)
    private InvestorStatus status;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private OffsetDateTime updatedAt;
}

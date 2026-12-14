package edu.fulldev.meridian_capital.application.dto.response;

import edu.fulldev.meridian_capital.domain.enums.InvestorStatus;
import edu.fulldev.meridian_capital.domain.enums.RiskProfile;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record InvestorResponse(

        UUID id,
        String fullName,
        String email,
        String document,
        LocalDate birthDate,
        RiskProfile riskProfile,
        InvestorStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}

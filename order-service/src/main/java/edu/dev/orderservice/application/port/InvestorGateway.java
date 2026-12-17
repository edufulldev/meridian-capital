package edu.dev.orderservice.application.port;

import java.util.UUID;

public interface InvestorGateway {

    InvestorData findById(UUID investorId);

    record InvestorData(
            UUID id,
            String status,
            String riskProfile
    ) {

        public boolean isActive() {
            return "ACTIVE".equals(status);
        }
    }
}

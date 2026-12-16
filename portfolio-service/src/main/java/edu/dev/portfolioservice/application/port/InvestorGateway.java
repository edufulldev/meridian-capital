package edu.dev.portfolioservice.application.port;

import java.util.UUID;

public interface InvestorGateway {

    InvestorData findById(UUID investorId);

    record InvestorData(UUID id, String status) {

        public boolean isActive() {
            return "ACTIVE".equals(status);
        }
    }
}

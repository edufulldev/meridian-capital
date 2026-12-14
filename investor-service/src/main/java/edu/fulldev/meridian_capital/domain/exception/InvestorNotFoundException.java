package edu.fulldev.meridian_capital.domain.exception;

import java.util.UUID;

public class InvestorNotFoundException extends DomainException {
    public InvestorNotFoundException(UUID id) {

        super("Investidor não encontrado: " + id);
    }
}

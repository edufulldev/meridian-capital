package edu.dev.marketservice.domain.exception;

public class QuoteNotFoundException extends DomainException {

    public QuoteNotFoundException(String ticker) {
        super("Cotação não encontrada para o ativo: " + ticker);
    }
}

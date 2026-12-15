package edu.dev.marketservice.domain.exception;

public class DuplicateAssetException extends DomainException {

    public DuplicateAssetException(String ticker) {
        super("Já existe um ativo com o ticker: " + ticker);
    }
}

package edu.dev.marketservice.domain.exception;

public class AssetNotFoundException extends DomainException {
    public AssetNotFoundException(String identifier) {
        super("Ativo não encontrado: " + identifier);
    }
}

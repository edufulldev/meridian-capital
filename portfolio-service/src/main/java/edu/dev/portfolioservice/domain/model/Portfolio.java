package edu.dev.portfolioservice.domain.model;

import edu.dev.portfolioservice.domain.enums.Currency;
import edu.dev.portfolioservice.domain.exception.ConflictException;
import edu.dev.portfolioservice.domain.exception.ValidationException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import java.util.UUID;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Portfolio {

    private UUID id;
    private UUID investorId;
    private BigDecimal availableBalance;
    private BigDecimal reservedBalance;
    private Currency currency;
    private Long version;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static Portfolio create(UUID investorId) {

        if (investorId == null) {
            throw new ValidationException("Investidor é obrigatório");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        return new Portfolio(
                UUID.randomUUID(),
                investorId,
                BigDecimal.ZERO.setScale(2),
                BigDecimal.ZERO.setScale(2),
                Currency.BRL,
                null,
                now,
                now
        );
    }

    public static Portfolio restore(
            UUID id,
            UUID investorId,
            BigDecimal availableBalance,
            BigDecimal reservedBalance,
            Currency currency,
            Long version,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {

        return new Portfolio(
                id,
                investorId,
                availableBalance,
                reservedBalance,
                currency,
                version,
                createdAt,
                updatedAt
        );
    }

    public void deposit(BigDecimal amount) {

        amount = validateAmount(amount);
        availableBalance = validateBalance(availableBalance.add(amount));
        updateTimestamp();
    }

    public void withdraw(BigDecimal amount) {

        amount = validateAmount(amount);
        validateAvailableBalance(amount);
        availableBalance = availableBalance.subtract(amount);
        updateTimestamp();
    }

    public void reserve(BigDecimal amount) {

        amount = validateAmount(amount);
        validateAvailableBalance(amount);
        BigDecimal newReservedBalance = validateBalance(reservedBalance.add(amount));

        availableBalance = availableBalance.subtract(amount);
        reservedBalance = newReservedBalance;

        updateTimestamp();
    }

    public void release(BigDecimal amount) {

        amount = validateAmount(amount);
        validateReservedBalance(amount);
        BigDecimal newAvailableBalance = validateBalance(availableBalance.add(amount));

        reservedBalance = reservedBalance.subtract(amount);
        availableBalance = newAvailableBalance;

        updateTimestamp();
    }

    public void settleBuy(BigDecimal amount) {

        amount = validateAmount(amount);
        validateReservedBalance(amount);
        reservedBalance = reservedBalance.subtract(amount);

        updateTimestamp();
    }

    public void settleSell(BigDecimal amount) {
        deposit(amount);
    }

    public BigDecimal getTotalBalance() {

        return availableBalance.add(reservedBalance);
    }

    public boolean hasAvailableBalance(BigDecimal amount) {

        return amount != null
                && amount.signum() > 0
                && availableBalance.compareTo(amount) >= 0;
    }

    private BigDecimal validateAmount(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {
            throw new ValidationException("O valor deve ser maior que zero");
        }
        BigDecimal normalized = amount.stripTrailingZeros();

        if (normalized.scale() > 2 || normalized.precision() - normalized.scale() > 17) {

            throw new ValidationException("Valor financeiro fora dos limites permitidos");
        }

        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    private BigDecimal validateBalance(BigDecimal balance) {

        if (balance.precision() > 19) {
            throw new ConflictException("Limite máximo de saldo excedido");
        }

        return balance;
    }

    private void validateAvailableBalance(BigDecimal amount) {

        if (availableBalance.compareTo(amount) < 0) {
            throw new ConflictException("Saldo disponível insuficiente");
        }

    }

    private void validateReservedBalance(BigDecimal amount) {

        if (reservedBalance.compareTo(amount) < 0) {
            throw new ConflictException("Saldo reservado insuficiente");
        }
    }

    private void updateTimestamp() {

        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

}

package edu.dev.portfolioservice.domain.model;

import edu.dev.portfolioservice.domain.enums.CashTransactionType;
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
public class CashTransaction {

    private final UUID id;
    private final UUID portfolioId;
    private final CashTransactionType transactionType;
    private final BigDecimal amount;
    private final BigDecimal balanceBefore;
    private final BigDecimal balanceAfter;
    private final BigDecimal reservedBefore;
    private final BigDecimal reservedAfter;
    private final UUID referenceId;
    private final String description;
    private final OffsetDateTime createdAt;

    public static CashTransaction create(
            UUID portfolioId,
            CashTransactionType transactionType,
            BigDecimal amount,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter,
            BigDecimal reservedBefore,
            BigDecimal reservedAfter,
            UUID referenceId,
            String description
    ) {

        if (portfolioId == null) {
            throw new ValidationException("Carteira é obrigatória");
        }

        if (transactionType == null) {
            throw new ValidationException("Tipo de movimentação é obrigatório");
        }

        amount = validateMoney(amount);

        if (amount.signum() <= 0) {
            throw new ValidationException("Valor da movimentação deve ser maior que zero");
        }

        balanceBefore = validateMoney(balanceBefore);
        balanceAfter = validateMoney(balanceAfter);
        reservedBefore = validateMoney(reservedBefore);
        reservedAfter = validateMoney(reservedAfter);

        validateTransaction(
                transactionType,
                amount,
                balanceBefore,
                balanceAfter,
                reservedBefore,
                reservedAfter
        );

        if (description != null && description.length() > 255) {
            throw new ValidationException("Descrição deve possuir até 255 caracteres");
        }

        return new CashTransaction(
                UUID.randomUUID(),
                portfolioId,
                transactionType,
                amount,
                balanceBefore,
                balanceAfter,
                reservedBefore,
                reservedAfter,
                referenceId,
                description,
                OffsetDateTime.now(ZoneOffset.UTC)
        );
    }

    public static CashTransaction restore(
            UUID id,
            UUID portfolioId,
            CashTransactionType transactionType,
            BigDecimal amount,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter,
            BigDecimal reservedBefore,
            BigDecimal reservedAfter,
            UUID referenceId,
            String description,
            OffsetDateTime createdAt
    ) {

        return new CashTransaction(
                id,
                portfolioId,
                transactionType,
                amount,
                balanceBefore,
                balanceAfter,
                reservedBefore,
                reservedAfter,
                referenceId,
                description,
                createdAt
        );
    }

    private static BigDecimal validateMoney(BigDecimal value) {

        if (value == null || value.signum() < 0) {
            throw new ValidationException("Valor financeiro inválido");
        }

        BigDecimal normalized = value.stripTrailingZeros();

        if (normalized.scale() > 2 || normalized.precision() - normalized.scale() > 17) {

            throw new ValidationException("Valor financeiro fora dos limites permitidos");
        }

        return value.setScale(2, RoundingMode.UNNECESSARY);
    }

    private static void validateTransaction(
            CashTransactionType type,
            BigDecimal amount,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter,
            BigDecimal reservedBefore,
            BigDecimal reservedAfter
    ) {

        BigDecimal balanceChange = balanceAfter.subtract(balanceBefore);
        BigDecimal reservedChange = reservedAfter.subtract(reservedBefore);

        boolean valid = switch (type) {

            case DEPOSIT, SELL_SETTLEMENT ->
                    balanceChange.compareTo(amount) == 0
                            && reservedChange.signum() == 0;

            case WITHDRAWAL ->
                    balanceChange.compareTo(amount.negate()) == 0
                            && reservedChange.signum() == 0;

            case RESERVATION ->
                    balanceChange.compareTo(amount.negate()) == 0
                            && reservedChange.compareTo(amount) == 0;

            case RELEASE ->
                    balanceChange.compareTo(amount) == 0
                            && reservedChange.compareTo(amount.negate()) == 0;

            case BUY_SETTLEMENT ->
                    balanceChange.signum() == 0
                            && reservedChange.compareTo(amount.negate()) == 0;
        };

        if (!valid) {
            throw new ValidationException(
                    "Movimentação financeira inconsistente"
            );
        }
    }
}
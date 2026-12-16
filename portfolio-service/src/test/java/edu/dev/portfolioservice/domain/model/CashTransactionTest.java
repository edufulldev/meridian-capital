package edu.dev.portfolioservice.domain.model;

import edu.dev.portfolioservice.domain.enums.CashTransactionType;
import edu.dev.portfolioservice.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CashTransactionTest {

    private UUID portfolioId;

    @BeforeEach
    void setUp() {
        portfolioId = UUID.randomUUID();
    }

    @Test
    void shouldCreateDeposit() {

        CashTransaction transaction = createTransaction(
                CashTransactionType.DEPOSIT,
                "1000.00",
                "0.00",
                "1000.00",
                "0.00",
                "0.00"
        );

        assertThat(transaction.getId()).isNotNull();
        assertThat(transaction.getPortfolioId()).isEqualTo(portfolioId);
        assertThat(transaction.getCreatedAt()).isNotNull();

        assertThat(transaction.getTransactionType())
                .isEqualTo(CashTransactionType.DEPOSIT);

        assertThat(transaction.getAmount())
                .isEqualByComparingTo("1000.00");

        assertThat(transaction.getBalanceAfter())
                .isEqualByComparingTo("1000.00");
    }

    @Test
    void shouldCreateWithdrawal() {

        CashTransaction transaction = createTransaction(
                CashTransactionType.WITHDRAWAL,
                "300.00",
                "1000.00",
                "700.00",
                "0.00",
                "0.00"
        );

        assertThat(transaction.getBalanceAfter())
                .isEqualByComparingTo("700.00");
    }

    @Test
    void shouldCreateReservation() {

        CashTransaction transaction = createTransaction(
                CashTransactionType.RESERVATION,
                "400.00",
                "1000.00",
                "600.00",
                "0.00",
                "400.00"
        );

        assertThat(transaction.getBalanceAfter())
                .isEqualByComparingTo("600.00");

        assertThat(transaction.getReservedAfter())
                .isEqualByComparingTo("400.00");
    }

    @Test
    void shouldCreateRelease() {

        CashTransaction transaction = createTransaction(
                CashTransactionType.RELEASE,
                "200.00",
                "600.00",
                "800.00",
                "400.00",
                "200.00"
        );

        assertThat(transaction.getBalanceAfter())
                .isEqualByComparingTo("800.00");

        assertThat(transaction.getReservedAfter())
                .isEqualByComparingTo("200.00");
    }

    @Test
    void shouldCreateBuySettlement() {

        CashTransaction transaction = createTransaction(
                CashTransactionType.BUY_SETTLEMENT,
                "400.00",
                "600.00",
                "600.00",
                "400.00",
                "0.00"
        );

        assertThat(transaction.getReservedAfter())
                .isEqualByComparingTo("0.00");
    }

    @Test
    void shouldCreateSellSettlement() {

        CashTransaction transaction = createTransaction(
                CashTransactionType.SELL_SETTLEMENT,
                "500.00",
                "600.00",
                "1100.00",
                "0.00",
                "0.00"
        );

        assertThat(transaction.getBalanceAfter())
                .isEqualByComparingTo("1100.00");
    }

    @Test
    void shouldRejectNullPortfolio() {

        portfolioId = null;

        assertThatThrownBy(() -> createTransaction(
                CashTransactionType.DEPOSIT,
                "100.00",
                "0.00",
                "100.00",
                "0.00",
                "0.00"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectNullTransactionType() {

        assertThatThrownBy(() -> createTransaction(
                null,
                "100.00",
                "0.00",
                "100.00",
                "0.00",
                "0.00"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectZeroAmount() {

        assertThatThrownBy(() -> createTransaction(
                CashTransactionType.DEPOSIT,
                "0.00",
                "0.00",
                "0.00",
                "0.00",
                "0.00"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectNegativeAmount() {

        assertThatThrownBy(() -> createTransaction(
                CashTransactionType.DEPOSIT,
                "-100.00",
                "0.00",
                "0.00",
                "0.00",
                "0.00"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectNegativeBalance() {

        assertThatThrownBy(() -> createTransaction(
                CashTransactionType.WITHDRAWAL,
                "200.00",
                "100.00",
                "-100.00",
                "0.00",
                "0.00"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectInvalidDecimalScale() {

        assertThatThrownBy(() -> createTransaction(
                CashTransactionType.DEPOSIT,
                "100.123",
                "0.00",
                "100.123",
                "0.00",
                "0.00"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectInconsistentDeposit() {

        assertThatThrownBy(() -> createTransaction(
                CashTransactionType.DEPOSIT,
                "1000.00",
                "0.00",
                "500.00",
                "0.00",
                "0.00"
        )).isInstanceOf(ValidationException.class)
                .hasMessage("Movimentação financeira inconsistente");
    }

    @Test
    void shouldRejectInconsistentReservation() {

        assertThatThrownBy(() -> createTransaction(
                CashTransactionType.RESERVATION,
                "400.00",
                "1000.00",
                "600.00",
                "0.00",
                "200.00"
        )).isInstanceOf(ValidationException.class)
                .hasMessage("Movimentação financeira inconsistente");
    }

    @Test
    void shouldRejectInvalidDescription() {

        assertThatThrownBy(() -> CashTransaction.create(
                portfolioId,
                CashTransactionType.DEPOSIT,
                new BigDecimal("100.00"),
                BigDecimal.ZERO,
                new BigDecimal("100.00"),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                null,
                "A".repeat(256)
        )).isInstanceOf(ValidationException.class);
    }

    private CashTransaction createTransaction(
            CashTransactionType type,
            String amount,
            String balanceBefore,
            String balanceAfter,
            String reservedBefore,
            String reservedAfter
    ) {

        return CashTransaction.create(
                portfolioId,
                type,
                new BigDecimal(amount),
                new BigDecimal(balanceBefore),
                new BigDecimal(balanceAfter),
                new BigDecimal(reservedBefore),
                new BigDecimal(reservedAfter),
                null,
                "Movimentação financeira de teste"
        );
    }
}
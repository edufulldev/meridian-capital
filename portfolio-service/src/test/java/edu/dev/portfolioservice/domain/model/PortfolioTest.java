package edu.dev.portfolioservice.domain.model;

import edu.dev.portfolioservice.domain.enums.Currency;
import edu.dev.portfolioservice.domain.exception.ConflictException;
import edu.dev.portfolioservice.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PortfolioTest {

    private Portfolio portfolio;

    @BeforeEach
    void setUp() {
        portfolio = Portfolio.create(UUID.randomUUID());
    }

    @Test
    void shouldCreatePortfolio() {

        assertThat(portfolio.getId()).isNotNull();
        assertThat(portfolio.getInvestorId()).isNotNull();
        assertThat(portfolio.getCurrency()).isEqualTo(Currency.BRL);
        assertThat(portfolio.getAvailableBalance()).isEqualByComparingTo("0.00");
        assertThat(portfolio.getReservedBalance()).isEqualByComparingTo("0.00");
        assertThat(portfolio.getCreatedAt()).isNotNull();
        assertThat(portfolio.getVersion()).isNull();
    }

    @Test
    void shouldRejectNullInvestor() {

        assertThatThrownBy(() -> Portfolio.create(null))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldDepositMoney() {

        portfolio.deposit(new BigDecimal("1000.00"));

        assertThat(portfolio.getAvailableBalance())
                .isEqualByComparingTo("1000.00");
    }

    @Test
    void shouldRejectNegativeDeposit() {

        assertThatThrownBy(() ->
                portfolio.deposit(new BigDecimal("-100.00")))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectZeroDeposit() {

        assertThatThrownBy(() ->
                portfolio.deposit(BigDecimal.ZERO))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectNullDeposit() {

        assertThatThrownBy(() -> portfolio.deposit(null))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectInvalidDecimalScale() {

        assertThatThrownBy(() ->
                portfolio.deposit(new BigDecimal("10.123")))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldWithdrawMoney() {

        portfolio.deposit(new BigDecimal("1000.00"));
        portfolio.withdraw(new BigDecimal("300.00"));

        assertThat(portfolio.getAvailableBalance())
                .isEqualByComparingTo("700.00");
    }

    @Test
    void shouldRejectWithdrawalWithInsufficientBalance() {

        portfolio.deposit(new BigDecimal("100.00"));

        assertThatThrownBy(() ->
                portfolio.withdraw(new BigDecimal("200.00")))
                .isInstanceOf(ConflictException.class);

        assertThat(portfolio.getAvailableBalance())
                .isEqualByComparingTo("100.00");
    }

    @Test
    void shouldReserveBalance() {

        portfolio.deposit(new BigDecimal("1000.00"));
        portfolio.reserve(new BigDecimal("400.00"));

        assertThat(portfolio.getAvailableBalance())
                .isEqualByComparingTo("600.00");

        assertThat(portfolio.getReservedBalance())
                .isEqualByComparingTo("400.00");
    }

    @Test
    void shouldRejectReservationWithInsufficientBalance() {

        assertThatThrownBy(() ->
                portfolio.reserve(new BigDecimal("500.00")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldReleaseReservedBalance() {

        portfolio.deposit(new BigDecimal("1000.00"));
        portfolio.reserve(new BigDecimal("400.00"));
        portfolio.release(new BigDecimal("200.00"));

        assertThat(portfolio.getAvailableBalance())
                .isEqualByComparingTo("800.00");

        assertThat(portfolio.getReservedBalance())
                .isEqualByComparingTo("200.00");
    }

    @Test
    void shouldRejectReleaseWithInsufficientReservedBalance() {

        assertThatThrownBy(() ->
                portfolio.release(new BigDecimal("100.00")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldSettleBuy() {

        portfolio.deposit(new BigDecimal("1000.00"));
        portfolio.reserve(new BigDecimal("400.00"));
        portfolio.settleBuy(new BigDecimal("400.00"));

        assertThat(portfolio.getAvailableBalance())
                .isEqualByComparingTo("600.00");

        assertThat(portfolio.getReservedBalance())
                .isEqualByComparingTo("0.00");
    }

    @Test
    void shouldRejectBuyWithInsufficientReservedBalance() {

        assertThatThrownBy(() ->
                portfolio.settleBuy(new BigDecimal("500.00")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldSettleSell() {

        portfolio.deposit(new BigDecimal("1000.00"));
        portfolio.settleSell(new BigDecimal("500.00"));

        assertThat(portfolio.getAvailableBalance())
                .isEqualByComparingTo("1500.00");
    }

    @Test
    void shouldCalculateTotalBalance() {

        portfolio.deposit(new BigDecimal("1000.00"));
        portfolio.reserve(new BigDecimal("300.00"));

        assertThat(portfolio.getTotalBalance())
                .isEqualByComparingTo("1000.00");
    }

    @Test
    void shouldCheckAvailableBalance() {

        portfolio.deposit(new BigDecimal("1000.00"));

        assertThat(portfolio.hasAvailableBalance(
                new BigDecimal("500.00"))).isTrue();

        assertThat(portfolio.hasAvailableBalance(
                new BigDecimal("1500.00"))).isFalse();
    }

    @Test
    void shouldRejectBalanceOverflow() {

        portfolio.deposit(new BigDecimal("99999999999999999.99"));

        assertThatThrownBy(() ->
                portfolio.deposit(new BigDecimal("0.01")))
                .isInstanceOf(ConflictException.class);

        assertThat(portfolio.getAvailableBalance())
                .isEqualByComparingTo("99999999999999999.99");
    }
}
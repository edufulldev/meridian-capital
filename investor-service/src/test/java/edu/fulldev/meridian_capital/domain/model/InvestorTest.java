package edu.fulldev.meridian_capital.domain.model;

import edu.fulldev.meridian_capital.domain.enums.InvestorStatus;
import edu.fulldev.meridian_capital.domain.enums.RiskProfile;
import edu.fulldev.meridian_capital.domain.exception.InvalidInvestorException;
import edu.fulldev.meridian_capital.domain.exception.InvalidInvestorStatusException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InvestorTest {

    private Investor createInvestor() {

        return Investor.create(
                "João Silva",
                "joao@example.com",
                "529.982.247-25",
                LocalDate.of(1990, 5, 10),
                RiskProfile.MODERATE
        );
    }

    @Test
    @DisplayName("Deve criar um investidor ativo")
    void shouldCreateInvestor() {

        Investor investor = createInvestor();

        assertThat(investor.getId()).isNotNull();
        assertThat(investor.getFullName()).isEqualTo("João Silva");
        assertThat(investor.getStatus()).isEqualTo(InvestorStatus.ACTIVE);
        assertThat(investor.getDocument()).isEqualTo("52998224725");
        assertThat(investor.getCreatedAt()).isNotNull();
        assertThat(investor.getUpdatedAt()).isNotNull();
        assertThat(investor.canOperate()).isTrue();

    }

    @Test
    @DisplayName("Deve rejeitar nome inválido")
    void shouldRejectInvalidName() {

        assertThatThrownBy(() -> Investor.create(
                "",
                "joao@example.com",
                "52998224725",
                LocalDate.of(1990, 5, 10),
                RiskProfile.MODERATE
        )).isInstanceOf(InvalidInvestorException.class);
    }

    @Test
    @DisplayName("Deve rejeitar e-mail inválido")
    void shouldRejectInvalidEmail() {

        assertThatThrownBy(() -> Investor.create(
                "João Silva",
                "email-invalido",
                "52998224725",
                LocalDate.of(1990, 5, 10),
                RiskProfile.MODERATE
        )).isInstanceOf(InvalidInvestorException.class);
    }

    @Test
    @DisplayName("Deve rejeitar CPF inválido")
    void shouldRejectInvalidCpf() {

        assertThatThrownBy(() -> Investor.create(
                "João Silva",
                "joao@example.com",
                "11111111111",
                LocalDate.of(1990, 5, 10),
                RiskProfile.MODERATE
        )).isInstanceOf(InvalidInvestorException.class);
    }

    @Test
    @DisplayName("Deve rejeitar investidor menor de idade")
    void shouldRejectUnderageInvestor() {

        assertThatThrownBy(() -> Investor.create(
                "João Silva",
                "joao@example.com",
                "52998224725",
                LocalDate.now().minusYears(17),
                RiskProfile.MODERATE
        )).isInstanceOf(InvalidInvestorException.class);
    }

    @Test
    @DisplayName("Deve rejeitar perfil de risco nulo")
    void shouldRejectNullRiskProfile() {

        assertThatThrownBy(() -> Investor.create(
                "João Silva",
                "joao@example.com",
                "52998224725",
                LocalDate.of(1990, 5, 10),
                null
        )).isInstanceOf(InvalidInvestorException.class);
    }

    @Test
    @DisplayName("Deve atualizar os dados do investidor")
    void shouldUpdateInvestor() {

        Investor investor = createInvestor();

        investor.update(
                "João Silva Santos",
                "joao.santos@example.com",
                RiskProfile.AGGRESSIVE
        );

        assertThat(investor.getFullName()).isEqualTo("João Silva Santos");
        assertThat(investor.getEmail()).isEqualTo("joao.santos@example.com");
        assertThat(investor.getRiskProfile()).isEqualTo(RiskProfile.AGGRESSIVE);
    }

    @Test
    @DisplayName("Deve desativar um investidor ativo")
    void shouldDeactivateInvestor() {

        Investor investor = createInvestor();
        investor.deactivate();

        assertThat(investor.getStatus()).isEqualTo(InvestorStatus.INACTIVE);
        assertThat(investor.canOperate()).isFalse();
    }

    @Test
    @DisplayName("Deve ativar um investidor inativo")
    void shouldActivateInvestor() {

        Investor investor = createInvestor();

        investor.deactivate();
        investor.activate();

        assertThat(investor.getStatus()).isEqualTo(InvestorStatus.ACTIVE);
        assertThat(investor.canOperate()).isTrue();
    }

    @Test
    @DisplayName("Deve bloquear um investidor ativo")
    void shouldBlockInvestor() {

        Investor investor = createInvestor();
        investor.block();

        assertThat(investor.getStatus()).isEqualTo(InvestorStatus.BLOCKED);
        assertThat(investor.canOperate()).isFalse();
    }

    @Test
    @DisplayName("Deve desbloquear um investidor")
    void shouldUnblockInvestor() {

        Investor investor = createInvestor();

        investor.block();
        investor.unblock();

        assertThat(investor.getStatus()).isEqualTo(InvestorStatus.INACTIVE);
    }

    @Test
    @DisplayName("Não deve ativar um investidor bloqueado")
    void shouldNotActivateBlockedInvestor() {

        Investor investor = createInvestor();

        investor.block();

        assertThatThrownBy(investor::activate)
                .isInstanceOf(InvalidInvestorStatusException.class);
    }
}
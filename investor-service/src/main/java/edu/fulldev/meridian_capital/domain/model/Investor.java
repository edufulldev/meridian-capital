
package edu.fulldev.meridian_capital.domain.model;

import edu.fulldev.meridian_capital.domain.enums.InvestorStatus;
import edu.fulldev.meridian_capital.domain.enums.RiskProfile;
import edu.fulldev.meridian_capital.domain.exception.InvalidInvestorException;
import edu.fulldev.meridian_capital.domain.exception.InvalidInvestorStatusException;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Investor {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UUID id;

    private String fullName;
    private String email;
    private final String document;
    private final LocalDate birthDate;
    private RiskProfile riskProfile;
    private InvestorStatus status;

    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static Investor create(
            String fullName,
            String email,
            String document,
            LocalDate birthDate,
            RiskProfile riskProfile
    ) {
        validateFullName(fullName);
        validateEmail(email);
        validateBirthDate(birthDate);
        validateRiskProfile(riskProfile);

        String normalizedDocument = normalizeDocument(document);

        validateDocument(normalizedDocument);

        OffsetDateTime now = OffsetDateTime.now();

        return new Investor(
                UUID.randomUUID(),
                fullName.trim(),
                email.trim().toLowerCase(Locale.ROOT),
                normalizedDocument,
                birthDate,
                riskProfile,
                InvestorStatus.ACTIVE,
                now,
                now
        );
    }

    public static Investor restore(
            UUID id,
            String fullName,
            String email,
            String document,
            LocalDate birthDate,
            RiskProfile riskProfile,
            InvestorStatus status,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
        return new Investor(
                id,
                fullName,
                email,
                document,
                birthDate,
                riskProfile,
                status,
                createdAt,
                updatedAt
        );
    }

    public void update(
            String fullName,
            String email,
            RiskProfile riskProfile
    ) {
        validateFullName(fullName);
        validateEmail(email);
        validateRiskProfile(riskProfile);

        this.fullName = fullName.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.riskProfile = riskProfile;

        touch();
    }

    public void activate() {

        if (status != InvestorStatus.INACTIVE) {
            throw new InvalidInvestorStatusException(
                    "Somente investidores inativos podem ser ativados"
            );
        }

        this.status = InvestorStatus.ACTIVE;
        touch();
    }

    public void deactivate() {

        if (status != InvestorStatus.ACTIVE) {
            throw new InvalidInvestorStatusException(
                    "Somente investidores ativos podem ser desativados"
            );
        }

        this.status = InvestorStatus.INACTIVE;
        touch();
    }

    public void block() {

        if (status != InvestorStatus.ACTIVE) {
            throw new InvalidInvestorStatusException(
                    "Somente investidores ativos podem ser bloqueados"
            );
        }

        this.status = InvestorStatus.BLOCKED;
        touch();
    }

    public void unblock() {

        if (status != InvestorStatus.BLOCKED) {
            throw new InvalidInvestorStatusException(
                    "Somente investidores bloqueados podem ser desbloqueados"
            );
        }

        this.status = InvestorStatus.INACTIVE;
        touch();
    }

    public boolean canOperate() {
        return status == InvestorStatus.ACTIVE;
    }

    private void touch() {
        this.updatedAt = OffsetDateTime.now();
    }

    private static void validateFullName(String fullName) {

        if (fullName == null || fullName.isBlank()) {
            throw new InvalidInvestorException(
                    "O nome completo é obrigatório"
            );
        }

        if (fullName.trim().length() > 150) {
            throw new InvalidInvestorException(
                    "O nome completo deve possuir até 150 caracteres"
            );
        }
    }

    private static void validateEmail(String email) {

        if (email == null
                || email.trim().length() > 150
                || !EMAIL_PATTERN.matcher(email.trim()).matches()) {

            throw new InvalidInvestorException(
                    "O e-mail informado é inválido"
            );
        }
    }

    private static String normalizeDocument(String document) {

        if (document == null || document.isBlank()) {
            throw new InvalidInvestorException(
                    "O CPF é obrigatório"
            );
        }

        return document.trim()
                .replace(".", "")
                .replace("-", "");
    }

    private static void validateDocument(String document) {

        if (!document.matches("[0-9]{11}")
                || document.chars().distinct().count() == 1) {

            throw new InvalidInvestorException(
                    "O CPF informado é inválido"
            );
        }

        int firstDigit = calculateCpfDigit(document, 9);
        int secondDigit = calculateCpfDigit(document, 10);

        if (firstDigit != document.charAt(9) - '0'
                || secondDigit != document.charAt(10) - '0') {

            throw new InvalidInvestorException(
                    "O CPF informado é inválido"
            );
        }
    }

    private static int calculateCpfDigit(
            String document,
            int length
    ) {
        int sum = 0;

        for (int i = 0; i < length; i++) {
            int digit = document.charAt(i) - '0';
            sum += digit * (length + 1 - i);
        }

        int remainder = sum % 11;

        return remainder < 2 ? 0 : 11 - remainder;
    }

    private static void validateBirthDate(LocalDate birthDate) {

        if (birthDate == null) {
            throw new InvalidInvestorException(
                    "A data de nascimento é obrigatória"
            );
        }

        if (birthDate.isAfter(LocalDate.now().minusYears(18))) {
            throw new InvalidInvestorException(
                    "O investidor deve possuir pelo menos 18 anos"
            );
        }
    }

    private static void validateRiskProfile(RiskProfile riskProfile) {

        if (riskProfile == null) {
            throw new InvalidInvestorException(
                    "O perfil de risco é obrigatório"
            );
        }
    }
}

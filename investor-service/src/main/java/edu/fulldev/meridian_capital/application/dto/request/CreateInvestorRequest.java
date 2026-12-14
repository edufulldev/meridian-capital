package edu.fulldev.meridian_capital.application.dto.request;

import edu.fulldev.meridian_capital.domain.enums.RiskProfile;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateInvestorRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150)
        String fullName,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 150)
        String email,

        @NotBlank(message = "O CPF é obrigatório")
        @Size(max = 14)
        String document,

        @NotNull(message = "A data de nascimento é obrigatória")
        @Past(message = "A data de nascimento deve estar no passado")
        LocalDate birthDate,

        @NotNull(message = "O perfil de risco é obrigatório")
        RiskProfile riskProfile
) {
}

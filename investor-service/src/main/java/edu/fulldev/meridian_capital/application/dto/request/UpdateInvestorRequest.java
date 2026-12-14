package edu.fulldev.meridian_capital.application.dto.request;

import edu.fulldev.meridian_capital.domain.enums.RiskProfile;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateInvestorRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150)
        String fullName,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 150)
        String email,

        @NotNull(message = "O perfil de risco é obrigatório")
        RiskProfile riskProfile
) {
}

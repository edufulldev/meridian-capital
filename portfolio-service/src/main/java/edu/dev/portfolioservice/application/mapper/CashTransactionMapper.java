package edu.dev.portfolioservice.application.mapper;

import edu.dev.portfolioservice.application.dto.response.CashTransactionResponse;
import edu.dev.portfolioservice.domain.model.CashTransaction;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CashTransactionMapper {

    CashTransactionResponse toResponse(CashTransaction transaction);

    List<CashTransactionResponse> toResponseList(
            List<CashTransaction> transactions
    );
}

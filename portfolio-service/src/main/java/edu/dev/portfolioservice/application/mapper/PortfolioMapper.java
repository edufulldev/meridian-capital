package edu.dev.portfolioservice.application.mapper;

import edu.dev.portfolioservice.application.dto.response.PortfolioResponse;
import edu.dev.portfolioservice.domain.model.Portfolio;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PortfolioMapper {

    PortfolioResponse toResponse(Portfolio portfolio);

    List<PortfolioResponse> toResponseList(
            List<Portfolio> portfolios
    );
}

package edu.dev.marketservice.application.mapper;

import edu.dev.marketservice.application.dto.response.QuoteResponse;
import edu.dev.marketservice.domain.model.Quote;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface QuoteMapper {

    QuoteResponse toResponse(Quote quote);

    List<QuoteResponse> toResponseList(List<Quote> quotes);
}

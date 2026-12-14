package edu.fulldev.meridian_capital.application.mapper;

import edu.fulldev.meridian_capital.application.dto.response.InvestorResponse;
import edu.fulldev.meridian_capital.domain.model.Investor;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InvestorMapper {

    InvestorResponse toResponse(Investor investor);

    List<InvestorResponse> toResponseList(List<Investor> investors);
}

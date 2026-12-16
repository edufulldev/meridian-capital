package edu.dev.portfolioservice.application.mapper;

import edu.dev.portfolioservice.application.dto.response.PositionResponse;
import edu.dev.portfolioservice.domain.model.Position;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PositionMapper {

    PositionResponse toResponse(Position position);

    List<PositionResponse> toResponseList(
            List<Position> positions
    );
}

package edu.dev.marketservice.application.mapper;

import edu.dev.marketservice.application.dto.response.AssetResponse;
import edu.dev.marketservice.domain.model.Asset;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AssetMapper {

    AssetResponse toResponse(Asset asset);

    List<AssetResponse> toResponseList(List<Asset> assets);
}

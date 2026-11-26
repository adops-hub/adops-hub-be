package adops.adops_hub.mapper;

import adops.adops_hub.dto.AgencyRequest;
import adops.adops_hub.dto.AgencyResponse;
import adops.adops_hub.model.Agency;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AgencyMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Agency toEntity(AgencyRequest request);

    AgencyResponse toResponse(Agency agency);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(AgencyRequest request, @MappingTarget Agency agency);
}
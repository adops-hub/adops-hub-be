package adops.adops_hub.mapper;

import adops.adops_hub.dto.AdAccountResponse;
import adops.adops_hub.model.AdAccount;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AdAccountMapper {

    AdAccountResponse toResponse(AdAccount entity);
}
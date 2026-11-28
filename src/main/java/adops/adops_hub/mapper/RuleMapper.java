package adops.adops_hub.mapper;

import adops.adops_hub.dto.RuleResponse;
import adops.adops_hub.model.AutomationRule;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RuleMapper {

    RuleResponse toResponse(AutomationRule entity);
}
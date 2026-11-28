package adops.adops_hub.service;

import adops.adops_hub.dto.SimulationResponse;

import java.util.UUID;

public interface RuleSimulationService {

    /** Replays the rule over the last {@code days} days (default 14, max 30) and records that it was simulated. */
    SimulationResponse simulate(UUID agencyId, UUID ruleId, Integer days);
}
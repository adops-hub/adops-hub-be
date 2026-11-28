package adops.adops_hub.controller;

import adops.adops_hub.config.CommonErrorResponses;
import adops.adops_hub.config.CurrentAgencyId;
import adops.adops_hub.config.OpenApiConfig;
import adops.adops_hub.config.SecuredErrorResponses;
import adops.adops_hub.dto.CampaignMetricsResponse;
import adops.adops_hub.dto.DailySeriesResponse;
import adops.adops_hub.dto.MetricsSummaryResponse;
import adops.adops_hub.dto.PageResponse;
import adops.adops_hub.service.MetricQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/metrics")
@RequiredArgsConstructor
@Tag(name = "Metrics", description = "Performance of the synced ad accounts. Any signed-in user can read. "
        + "Every query is for exactly one client or one ad account, so money is always in a single currency.")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@CommonErrorResponses
@SecuredErrorResponses
public class MetricController {

    private final MetricQueryService metricQueryService;

    @GetMapping("/summary")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Totals for a period",
            description = "Totals plus CTR, CPC, CPA and ROAS, computed from the totals. "
                    + "Default period: the last 7 days in the client's time zone. Maximum: 92 days.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Totals (all zeros when nothing was synced)"),
            @ApiResponse(responseCode = "404", description = "Client or ad account not found")
    })
    public MetricsSummaryResponse summary(
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "Aggregate every account of this client. Send this OR adAccountId")
            @RequestParam(required = false) UUID clientId,
            @Parameter(description = "Only this ad account. Send this OR clientId")
            @RequestParam(required = false) UUID adAccountId,
            @Parameter(description = "First day, yyyy-MM-dd. Default: 6 days before 'to'")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Last day, yyyy-MM-dd. Default: today in the client's time zone")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return metricQueryService.summary(agencyId, clientId, adAccountId, from, to);
    }

    @GetMapping("/daily")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Day by day",
            description = "One entry for every day of the period, oldest first. Days with nothing synced come with "
                    + "hasData=false (unknown, not zero). The period is limited to 92 days, so this list is not paginated.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Daily series"),
            @ApiResponse(responseCode = "404", description = "Client or ad account not found")
    })
    public DailySeriesResponse daily(
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "Aggregate every account of this client. Send this OR adAccountId")
            @RequestParam(required = false) UUID clientId,
            @Parameter(description = "Only this ad account. Send this OR clientId")
            @RequestParam(required = false) UUID adAccountId,
            @Parameter(description = "First day, yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Last day, yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return metricQueryService.daily(agencyId, clientId, adAccountId, from, to);
    }

    @GetMapping("/campaigns")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "By campaign",
            description = "One row per campaign, paginated. Sort with sort=<field>,asc|desc (one field, default "
                    + "spend,desc). Fields: campaignName, spend, impressions, clicks, conversions, conversionValue, "
                    + "ctr, cpc, cpa, roas. Rows where the field is null (e.g. CPA without conversions) come last.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Campaign page"),
            @ApiResponse(responseCode = "400", description = "Invalid period, scope or sort field"),
            @ApiResponse(responseCode = "404", description = "Client or ad account not found")
    })
    public PageResponse<CampaignMetricsResponse> campaigns(
            @CurrentAgencyId UUID agencyId,
            @Parameter(description = "Aggregate every account of this client. Send this OR adAccountId")
            @RequestParam(required = false) UUID clientId,
            @Parameter(description = "Only this ad account. Send this OR clientId")
            @RequestParam(required = false) UUID adAccountId,
            @Parameter(description = "First day, yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Last day, yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return metricQueryService.campaigns(agencyId, clientId, adAccountId, from, to, pageable);
    }
}
package adops.adops_hub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.ZoneId;
import java.util.Currency;

@Schema(description = "Data required to create or replace a client")
public record ClientRequest(
        @Schema(description = "Client trade name, unique within the agency", example = "Clinica Sorriso",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 150)
        String name,

        @Schema(description = "Currency of the client's ad accounts, ISO 4217 code", example = "BRL",
                type = "string", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        Currency currency,

        @Schema(description = "Time zone used for the client's reports and daily rules, IANA zone id",
                example = "America/Sao_Paulo", type = "string", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        ZoneId timezone
) {
    public ClientRequest {
        name = name == null ? null : name.strip();
    }
}

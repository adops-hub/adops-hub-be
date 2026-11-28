package adops.adops_hub.enums;

import java.util.regex.Pattern;

public enum Platform {
    META("^act_\\d{5,20}$", "act_ followed by 5 to 20 digits, e.g. act_123456789"),
    GOOGLE("^\\d{3}-\\d{3}-\\d{4}$", "xxx-xxx-xxxx, e.g. 123-456-7890");

    private final Pattern externalIdPattern;
    private final String externalIdFormat;

    Platform(String externalIdRegex, String externalIdFormat) {
        this.externalIdPattern = Pattern.compile(externalIdRegex);
        this.externalIdFormat = externalIdFormat;
    }

    public boolean accepts(String externalAccountId) {
        return externalAccountId != null && externalIdPattern.matcher(externalAccountId).matches();
    }

    public String externalIdFormat() {
        return externalIdFormat;
    }
}

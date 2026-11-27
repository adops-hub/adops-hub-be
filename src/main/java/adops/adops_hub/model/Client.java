package adops.adops_hub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.ZoneId;
import java.util.Currency;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "client")
public class Client extends BaseEntity {

    @Column(name = "agency_id", nullable = false, updatable = false)
    private UUID agencyId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 3)
    private Currency currency;

    @Column(nullable = false, length = 50)
    private ZoneId timezone;
}
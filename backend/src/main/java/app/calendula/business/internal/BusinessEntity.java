package app.calendula.business.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

/** JPA mapping of {@code business.business}. Never leaves the Business module. */
@Entity
@Table(schema = "business", name = "business")
public class BusinessEntity {

  // Generated in the application on save; version 7 UUIDs are time-ordered, which keeps the
  // primary key index compact.
  @Id
  @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
  private UUID id;

  private String name;

  @Column(name = "time_zone")
  private String timeZone;

  @Column(name = "created_at")
  private Instant createdAt;

  /** For JPA only. */
  protected BusinessEntity() {}

  public BusinessEntity(String name, ZoneId timeZone, Instant createdAt) {
    this.name = name;
    this.timeZone = timeZone.getId();
    this.createdAt = createdAt;
  }

  public UUID getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public ZoneId getTimeZone() {
    return ZoneId.of(timeZone);
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}

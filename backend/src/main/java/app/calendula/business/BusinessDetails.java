package app.calendula.business;

import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

/** Read model of a business, returned by {@link BusinessService} and by the REST API. */
public record BusinessDetails(UUID id, String name, ZoneId timeZone, Instant createdAt) {}

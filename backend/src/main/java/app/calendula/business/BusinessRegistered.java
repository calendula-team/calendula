package app.calendula.business;

import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

/** Published after a new business is saved. Other modules react to it, e.g. to set defaults. */
public record BusinessRegistered(
    UUID businessId, String name, ZoneId timeZone, Instant occurredAt) {}

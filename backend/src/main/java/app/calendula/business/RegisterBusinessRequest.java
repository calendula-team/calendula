package app.calendula.business;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body of {@code POST /api/v1/businesses}. */
record RegisterBusinessRequest(
    @NotBlank @Size(max = 120) String name, @NotNull @TimeZoneId String timeZone) {}

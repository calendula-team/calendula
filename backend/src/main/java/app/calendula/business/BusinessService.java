package app.calendula.business;

import app.calendula.business.internal.BusinessEntity;
import app.calendula.business.internal.BusinessRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Entry point of the Business module for controllers and other modules. */
@Service
public class BusinessService {

  private final BusinessRepository repository;
  private final ApplicationEventPublisher events;
  private final Clock clock;

  BusinessService(BusinessRepository repository, ApplicationEventPublisher events, Clock clock) {
    this.repository = repository;
    this.events = events;
    this.clock = clock;
  }

  /**
   * Saves a new business and publishes {@link BusinessRegistered} in the same transaction, so the
   * event is recorded in the event publication registry only if the business is saved.
   */
  @Transactional
  public BusinessDetails register(String name, ZoneId timeZone) {
    // PostgreSQL keeps microseconds, so drop the nanoseconds to read back the same value.
    Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);
    BusinessEntity business = repository.save(new BusinessEntity(name, timeZone, now));
    events.publishEvent(
        new BusinessRegistered(business.getId(), business.getName(), business.getTimeZone(), now));
    return toDetails(business);
  }

  @Transactional(readOnly = true)
  public Optional<BusinessDetails> findById(UUID businessId) {
    return repository.findById(businessId).map(BusinessService::toDetails);
  }

  private static BusinessDetails toDetails(BusinessEntity business) {
    return new BusinessDetails(
        business.getId(), business.getName(), business.getTimeZone(), business.getCreatedAt());
  }
}

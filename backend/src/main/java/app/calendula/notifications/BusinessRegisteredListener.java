package app.calendula.notifications;

import app.calendula.business.BusinessRegistered;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/** Stub: a welcome email will go here. */
@Component
class BusinessRegisteredListener {

  private static final Logger log = LoggerFactory.getLogger(BusinessRegisteredListener.class);

  // Runs asynchronously after the publishing transaction commits, in its own transaction. Spring
  // Modulith marks the event publication as completed when this method returns without an error.
  @ApplicationModuleListener
  void on(BusinessRegistered event) {
    log.info("Business {} registered: {}", event.businessId(), event.name());
  }
}

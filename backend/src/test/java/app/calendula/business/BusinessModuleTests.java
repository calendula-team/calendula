package app.calendula.business;

import static org.assertj.core.api.Assertions.assertThat;

import app.calendula.TestcontainersConfiguration;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;

/** Starts only the Business module (no other modules' beans) with a real PostgreSQL. */
@ApplicationModuleTest
@Import(TestcontainersConfiguration.class)
class BusinessModuleTests {

  @Autowired BusinessService businesses;

  @Test
  void publishesBusinessRegistered(Scenario scenario) {
    ZoneId warsaw = ZoneId.of("Europe/Warsaw");

    scenario
        .stimulate(() -> businesses.register("Studio Kalina", warsaw))
        .andWaitForEventOfType(BusinessRegistered.class)
        .toArriveAndVerify((event, business) -> {
          assertThat(event.businessId()).isEqualTo(business.id());
          assertThat(event.name()).isEqualTo("Studio Kalina");
          assertThat(event.timeZone()).isEqualTo(warsaw);
          assertThat(event.occurredAt()).isEqualTo(business.createdAt());
        });
  }
}

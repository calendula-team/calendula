package app.calendula;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Entry point of the Calendula modular monolith.
 *
 * <p>Every direct sub-package of {@code app.calendula} is a Spring Modulith application module.
 */
@SpringBootApplication
public class CalendulaApplication {

  public static void main(String[] args) {
    SpringApplication.run(CalendulaApplication.class, args);
  }

  /** The only source of "now". Inject it instead of calling {@code Instant.now()}. */
  @Bean
  Clock clock() {
    return Clock.systemUTC();
  }
}

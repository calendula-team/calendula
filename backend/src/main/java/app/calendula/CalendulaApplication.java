package app.calendula;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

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
}

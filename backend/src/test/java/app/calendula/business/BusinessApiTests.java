package app.calendula.business;

import static org.assertj.core.api.Assertions.assertThat;

import app.calendula.TestcontainersConfiguration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/** The REST API end to end, against a real PostgreSQL in a container. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class BusinessApiTests {

  @Autowired MockMvcTester mvc;

  @Test
  void registersBusinessAndReadsItBack() throws Exception {
    MvcTestResult created =
        mvc.post()
            .uri("/api/v1/businesses")
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                """
                {"name": "Studio Kalina", "timeZone": "Europe/Warsaw"}
                """)
            .exchange();

    assertThat(created).hasStatus(HttpStatus.CREATED);
    assertThat(created).bodyJson().extractingPath("$.name").isEqualTo("Studio Kalina");
    assertThat(created).bodyJson().extractingPath("$.timeZone").isEqualTo("Europe/Warsaw");
    String location = created.getResponse().getHeader("Location");
    assertThat(location).contains("/api/v1/businesses/");

    assertThat(mvc.get().uri(location))
        .hasStatusOk()
        .bodyJson()
        .isEqualTo(created.getResponse().getContentAsString());
  }

  @Test
  void rejectsUnknownTimeZoneWithProblemDetail() {
    assertThat(
            mvc.post()
                .uri("/api/v1/businesses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"name": "Studio Kalina", "timeZone": "Mars/Olympus"}
                    """))
        .hasStatus(HttpStatus.BAD_REQUEST)
        .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
        .bodyJson()
        .extractingPath("$.status")
        .isEqualTo(400);
  }

  @Test
  void rejectsBlankName() {
    assertThat(
            mvc.post()
                .uri("/api/v1/businesses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"name": " ", "timeZone": "Europe/Warsaw"}
                    """))
        .hasStatus(HttpStatus.BAD_REQUEST)
        .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
  }

  @Test
  void returnsNotFoundForUnknownBusiness() {
    assertThat(mvc.get().uri("/api/v1/businesses/{id}", UUID.randomUUID()))
        .hasStatus(HttpStatus.NOT_FOUND)
        .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
  }
}

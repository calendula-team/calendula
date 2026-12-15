package app.calendula.business;

import jakarta.validation.Valid;
import java.net.URI;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/businesses")
class BusinessController {

  private final BusinessService businesses;

  BusinessController(BusinessService businesses) {
    this.businesses = businesses;
  }

  @PostMapping
  ResponseEntity<BusinessDetails> register(
      @Valid @RequestBody RegisterBusinessRequest request, UriComponentsBuilder uri) {
    BusinessDetails business = businesses.register(request.name(), ZoneId.of(request.timeZone()));
    URI location = uri.path("/api/v1/businesses/{businessId}").build(business.id());
    return ResponseEntity.created(location).body(business);
  }

  @GetMapping("/{businessId}")
  BusinessDetails get(@PathVariable UUID businessId) {
    return businesses
        .findById(businessId)
        .orElseThrow(() ->
            new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Business " + businessId + " not found"));
  }
}

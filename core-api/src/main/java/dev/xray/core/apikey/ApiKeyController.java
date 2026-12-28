package dev.xray.core.apikey;

import dev.xray.core.auth.Caller;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/api-keys")
public class ApiKeyController {
  public record CreateRequest(@NotBlank @Size(max = 100) String name) {}

  private final ApiKeyService service;
  public ApiKeyController(ApiKeyService service) { this.service = service; }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ApiKeyService.Created create(@AuthenticationPrincipal Caller caller,
                                      @Valid @RequestBody CreateRequest r) {
    return service.create(UUID.fromString(caller.id()), r.name());
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void revoke(@AuthenticationPrincipal Caller caller, @PathVariable UUID id) {
    service.revoke(UUID.fromString(caller.id()), id);
  }
}
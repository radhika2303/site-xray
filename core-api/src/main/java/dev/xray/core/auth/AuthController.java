package dev.xray.core.auth;

import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1")
public class AuthController {
  private final AuthService auth;
  public AuthController(AuthService auth) { this.auth = auth; }

  @PostMapping("/auth/register")
  @ResponseStatus(HttpStatus.CREATED)
  public void register(@Valid @RequestBody AuthDtos.RegisterRequest r) { auth.register(r); }

  @PostMapping("/auth/login")
  public AuthDtos.TokenResponse login(@Valid @RequestBody AuthDtos.LoginRequest r) {
    return auth.login(r);
  }

  @GetMapping("/me")
  public Map<String, String> me(Authentication a) {
    return Map.of("userId", a.getName());
  }
}
package dev.xray.core.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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

  @PostMapping("/auth/refresh")
  public AuthDtos.TokenResponse refresh(@Valid @RequestBody AuthDtos.RefreshRequest r) {
    return auth.refresh(r.refreshToken());
  }

  @PostMapping("/auth/logout")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void logout(@Valid @RequestBody AuthDtos.RefreshRequest r) { auth.logout(r.refreshToken()); }

  @GetMapping("/me")
  public Caller me(@AuthenticationPrincipal Caller caller) { return caller; }
}
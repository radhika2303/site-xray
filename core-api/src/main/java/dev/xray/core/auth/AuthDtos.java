package dev.xray.core.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
  private AuthDtos() {}
  public record RegisterRequest(@Email @NotBlank String email,
                                @NotBlank @Size(min = 8, max = 72) String password) {}
  public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
  public record TokenResponse(String accessToken, long expiresInSeconds) {}
}
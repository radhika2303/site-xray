package dev.xray.core.auth;

import dev.xray.core.common.ApiException;
import dev.xray.core.user.User;
import dev.xray.core.user.UserRepository;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final UserRepository users;
  private final PasswordEncoder encoder;
  private final JwtService jwt;
  private final RefreshTokenService refreshTokens;

  public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt,
                     RefreshTokenService refreshTokens) {
    this.users = users;
    this.encoder = encoder;
    this.jwt = jwt;
    this.refreshTokens = refreshTokens;
  }

  @Transactional
  public void register(AuthDtos.RegisterRequest r) {
    String email = r.email().toLowerCase();
    if (users.existsByEmail(email)) {
      throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
    }
    users.save(new User(email, encoder.encode(r.password())));
  }

  public AuthDtos.TokenResponse login(AuthDtos.LoginRequest r) {
    User user = users.findByEmail(r.email().toLowerCase())
        .filter(u -> encoder.matches(r.password(), u.getPasswordHash()))
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
    String refresh = refreshTokens.issue(user.getId(), UUID.randomUUID());
    return new AuthDtos.TokenResponse(jwt.generate(user), jwt.ttlSeconds(), refresh);
  }

  public AuthDtos.TokenResponse refresh(String raw) { return refreshTokens.rotate(raw); }

  public void logout(String raw) { refreshTokens.logout(raw); }
}
package dev.xray.core.auth;

import dev.xray.core.common.ApiException;
import dev.xray.core.user.User;
import dev.xray.core.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final UserRepository users;
  private final PasswordEncoder encoder;
  private final JwtService jwt;

  public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
    this.users = users;
    this.encoder = encoder;
    this.jwt = jwt;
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
    return new AuthDtos.TokenResponse(jwt.generate(user), jwt.ttlSeconds());
  }
}
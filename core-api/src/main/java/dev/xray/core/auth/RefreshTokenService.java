package dev.xray.core.auth;

import dev.xray.core.common.ApiException;
import dev.xray.core.common.TokenUtil;
import dev.xray.core.user.User;
import dev.xray.core.user.UserRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {
  private final RefreshTokenRepository repo;
  private final UserRepository users;
  private final JwtService jwt;
  private final long ttlDays;

  public RefreshTokenService(RefreshTokenRepository repo, UserRepository users, JwtService jwt,
                             @Value("${app.jwt.refresh-ttl-days}") long ttlDays) {
    this.repo = repo;
    this.users = users;
    this.jwt = jwt;
    this.ttlDays = ttlDays;
  }

  @Transactional
  public String issue(UUID userId, UUID familyId) {
    String raw = TokenUtil.randomToken(32);
    repo.save(new RefreshToken(userId, familyId, TokenUtil.sha256(raw),
        Instant.now().plus(ttlDays, ChronoUnit.DAYS)));
    return raw;
  }

  @Transactional(noRollbackFor = ApiException.class)
  public AuthDtos.TokenResponse rotate(String raw) {
    RefreshToken old = repo.findByTokenHash(TokenUtil.sha256(raw)).orElseThrow(this::invalid);
    if (old.isRevoked()) {            // reuse detected: kill the whole family
      repo.revokeFamily(old.getFamilyId());
      throw invalid();
    }
    if (old.getExpiresAt().isBefore(Instant.now())) throw invalid();
    old.revoke();
    User user = users.findById(old.getUserId()).orElseThrow(this::invalid);
    String next = issue(user.getId(), old.getFamilyId());
    return new AuthDtos.TokenResponse(jwt.generate(user), jwt.ttlSeconds(), next);
  }

  @Transactional
  public void logout(String raw) {
    repo.findByTokenHash(TokenUtil.sha256(raw))
        .ifPresent(t -> repo.revokeFamily(t.getFamilyId()));
  }

  private ApiException invalid() {
    return new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
  }
}
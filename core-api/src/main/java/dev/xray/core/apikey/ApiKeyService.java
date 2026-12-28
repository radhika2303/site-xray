package dev.xray.core.apikey;

import dev.xray.core.common.ApiException;
import dev.xray.core.common.TokenUtil;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApiKeyService {
  public record Created(UUID id, String name, String apiKey) {}

  private final ApiKeyRepository repo;
  public ApiKeyService(ApiKeyRepository repo) { this.repo = repo; }

  @Transactional
  public Created create(UUID userId, String name) {
    String prefix = TokenUtil.randomToken(6);                 // 8 chars
    String full = "xr_" + prefix + TokenUtil.randomToken(24); // shown only once
    ApiKey saved = repo.save(new ApiKey(userId, name, prefix, TokenUtil.sha256(full)));
    return new Created(saved.getId(), name, full);
  }

  public Optional<ApiKey> authenticate(String rawKey) {
    if (rawKey == null || !rawKey.startsWith("xr_") || rawKey.length() < 12) return Optional.empty();
    byte[] hash = TokenUtil.sha256(rawKey).getBytes(StandardCharsets.UTF_8);
    return repo.findByPrefixAndRevokedFalse(rawKey.substring(3, 11))
        .filter(k -> MessageDigest.isEqual(k.getKeyHash().getBytes(StandardCharsets.UTF_8), hash));
  }

  @Transactional
  public void revoke(UUID userId, UUID keyId) {
    ApiKey key = repo.findById(keyId).filter(k -> k.getUserId().equals(userId))
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "API key not found"));
    key.revoke();
  }
}
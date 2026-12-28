package dev.xray.core.apikey;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "api_keys")
public class ApiKey {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  @Column(name = "user_id", nullable = false) private UUID userId;
  @Column(nullable = false) private String name;
  @Column(nullable = false) private String prefix;
  @Column(name = "key_hash", nullable = false) private String keyHash;
  @Column(nullable = false) private boolean revoked;

  protected ApiKey() {}
  public ApiKey(UUID userId, String name, String prefix, String keyHash) {
    this.userId = userId;
    this.name = name;
    this.prefix = prefix;
    this.keyHash = keyHash;
  }
  public UUID getId() { return id; }
  public UUID getUserId() { return userId; }
  public String getKeyHash() { return keyHash; }
  public void revoke() { this.revoked = true; }
}
package dev.xray.core.admin;

import dev.xray.core.user.UserRepository;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
  private final UserRepository users;
  public AdminController(UserRepository users) { this.users = users; }

  @GetMapping("/stats")
  public Map<String, Long> stats() { return Map.of("users", users.count()); }
}
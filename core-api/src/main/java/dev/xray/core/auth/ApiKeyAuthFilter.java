package dev.xray.core.auth;

import dev.xray.core.apikey.ApiKeyService;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {
  private final ApiKeyService keys;
  public ApiKeyAuthFilter(ApiKeyService keys) { this.keys = keys; }

  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                                  FilterChain chain) throws ServletException, IOException {
    String raw = req.getHeader("X-API-Key");
    if (raw != null && SecurityContextHolder.getContext().getAuthentication() == null) {
      keys.authenticate(raw).ifPresent(k -> SecurityContextHolder.getContext().setAuthentication(
          new UsernamePasswordAuthenticationToken(
              new Caller("API_KEY", k.getUserId().toString(), "API"), null,
              List.of(new SimpleGrantedAuthority("ROLE_API")))));
    }
    chain.doFilter(req, res);
  }
}
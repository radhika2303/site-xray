package dev.xray.core.auth;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class InstallIdFilter extends OncePerRequestFilter {
  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                                  FilterChain chain) throws ServletException, IOException {
    String header = req.getHeader("X-Install-Id");
    if (header != null && SecurityContextHolder.getContext().getAuthentication() == null) {
      try {
        String id = UUID.fromString(header).toString();
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(new Caller("ANON", id, "ANON"), null,
                List.of(new SimpleGrantedAuthority("ROLE_ANON"))));
      } catch (IllegalArgumentException e) {
        // not a valid UUID: ignore
      }
    }
    chain.doFilter(req, res);
  }
}
package dev.xray.core;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.net.http.*;
import java.util.UUID;
import java.util.regex.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthFlowTest {

  static final GenericContainer<?> PG = new GenericContainer<>("postgres:16")
      .withEnv("POSTGRES_DB", "xray").withEnv("POSTGRES_USER", "xray")
      .withEnv("POSTGRES_PASSWORD", "xray").withExposedPorts(5432)
      .waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*\\n", 2));

  static { PG.start(); }

  @DynamicPropertySource
  static void props(DynamicPropertyRegistry r) {
    r.add("spring.datasource.url",
        () -> "jdbc:postgresql://" + PG.getHost() + ":" + PG.getMappedPort(5432) + "/xray");
  }

  @Value("${local.server.port}") int port;
  final HttpClient http = HttpClient.newHttpClient();

  HttpResponse<String> send(String method, String path, String json, String... headers) throws Exception {
    HttpRequest.Builder b = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
        .header("Content-Type", "application/json")
        .method(method, json == null ? HttpRequest.BodyPublishers.noBody()
                                     : HttpRequest.BodyPublishers.ofString(json));
    if (headers.length > 0) b.headers(headers);
    return http.send(b.build(), HttpResponse.BodyHandlers.ofString());
  }

  String field(String body, String name) {
    Matcher m = Pattern.compile("\"" + name + "\":\"([^\"]+)\"").matcher(body);
    if (!m.find()) throw new AssertionError(name + " missing in " + body);
    return m.group(1);
  }

  String loginBody() throws Exception {
    String creds = "{\"email\":\"" + UUID.randomUUID() + "@test.com\",\"password\":\"password123\"}";
    assertEquals(201, send("POST", "/v1/auth/register", creds).statusCode());
    return send("POST", "/v1/auth/login", creds).body();
  }

  @Test
  void refreshRotatesAndDetectsReuse() throws Exception {
    String r1 = field(loginBody(), "refreshToken");
    HttpResponse<String> second = send("POST", "/v1/auth/refresh", "{\"refreshToken\":\"" + r1 + "\"}");
    assertEquals(200, second.statusCode());
    String r2 = field(second.body(), "refreshToken");
    assertNotEquals(r1, r2);
    assertEquals(401, send("POST", "/v1/auth/refresh", "{\"refreshToken\":\"" + r1 + "\"}").statusCode());
    assertEquals(401, send("POST", "/v1/auth/refresh", "{\"refreshToken\":\"" + r2 + "\"}").statusCode());
  }

  @Test
  void userCannotOpenAdmin() throws Exception {
    String access = field(loginBody(), "accessToken");
    assertEquals(403, send("GET", "/v1/admin/stats", null, "Authorization", "Bearer " + access).statusCode());
  }

  @Test
  void apiKeyWorksButCannotCreateKeys() throws Exception {
    String access = field(loginBody(), "accessToken");
    HttpResponse<String> created = send("POST", "/v1/api-keys", "{\"name\":\"t\"}",
        "Authorization", "Bearer " + access);
    assertEquals(201, created.statusCode());
    String key = field(created.body(), "apiKey");
    HttpResponse<String> me = send("GET", "/v1/me", null, "X-API-Key", key);
    assertEquals(200, me.statusCode());
    assertTrue(me.body().contains("API_KEY"));
    assertEquals(403, send("POST", "/v1/api-keys", "{\"name\":\"x\"}", "X-API-Key", key).statusCode());
  }

  @Test
  void installIdIsAnonymousIdentity() throws Exception {
    HttpResponse<String> me = send("GET", "/v1/me", null, "X-Install-Id", UUID.randomUUID().toString());
    assertEquals(200, me.statusCode());
    assertTrue(me.body().contains("ANON"));
    assertEquals(401, send("GET", "/v1/me", null).statusCode());
  }
}
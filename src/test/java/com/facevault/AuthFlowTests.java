package com.facevault;

import com.facevault.events.entity.User;
import com.facevault.events.repository.EventRepo;
import com.facevault.events.repository.UserRepo;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AuthFlowTests {

    @Value("${local.server.port}")
    int port;
    @Autowired
    UserRepo userRepo;
    @Autowired
    EventRepo eventRepo;
    @Autowired
    JwtEncoder jwtEncoder;

    final HttpClient client = HttpClient.newHttpClient();

    @BeforeEach
    void clean() {
        eventRepo.deleteAll();
        userRepo.deleteAll();
    }

    HttpResponse<String> send(String method, String path, String token, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    String register(String email) throws Exception {
        HttpResponse<String> response = send("POST", "/auth/register", null,
                "{\"name\":\"Test\",\"email\":\"" + email + "\",\"password\":\"password123\"}");
        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.body()).doesNotContain("password");
        return JsonPath.read(response.body(), "$.uuid");
    }

    HttpResponse<String> login(String email, String password) throws Exception {
        return send("POST", "/auth/login", null,
                "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}");
    }

    String token(String email) throws Exception {
        HttpResponse<String> response = login(email, "password123");
        assertThat(response.statusCode()).isEqualTo(200);
        return JsonPath.read(response.body(), "$.token");
    }

    @Test
    void registerHashesPasswordAndLoginGivesWorkingToken() throws Exception {
        String id = register("A@Example.com");
        User saved = userRepo.findByEmail("a@example.com").orElseThrow();
        assertThat(saved.getPassword()).startsWith("$2").isNotEqualTo("password123");

        String token = token("a@example.com");
        HttpResponse<String> own = send("GET", "/user/" + id, token, null);
        assertThat(own.statusCode()).isEqualTo(200);
        assertThat(own.body()).contains("a@example.com").doesNotContain("password");
    }

    @Test
    void otherUsersEmailsArePrivate() throws Exception {
        register("a@example.com");
        String b = register("b@example.com");
        String token = token("a@example.com");
        HttpResponse<String> other = send("GET", "/user/" + b, token, null);
        assertThat(other.statusCode()).isEqualTo(200);
        assertThat(other.body()).contains("Test").doesNotContain("b@example.com");
        assertThat(send("GET", "/user", token, null).statusCode()).isEqualTo(404);
    }

    @Test
    void missingUsersGive404() throws Exception {
        String id = register("a@example.com");
        String token = token("a@example.com");
        assertThat(send("GET", "/user/" + UUID.randomUUID(), token, null).statusCode()).isEqualTo(404);

        // The token outlives the account
        assertThat(send("DELETE", "/user/" + id, token, null).statusCode()).isEqualTo(200);
        assertThat(send("GET", "/user/me", token, null).statusCode()).isEqualTo(404);
        assertThat(send("DELETE", "/user/" + id, token, null).statusCode()).isEqualTo(404);
        assertThat(send("POST", "/user/" + id, token,
                "{\"name\":\"N\",\"email\":\"n@example.com\"}").statusCode()).isEqualTo(404);
    }

    @Test
    void invalidEventsAreRejected() throws Exception {
        register("a@example.com");
        String token = token("a@example.com");
        String id = JsonPath.read(send("POST", "/events", token, "{\"name\":\"Party\"}").body(), "$.id");
        String tooLong = "x".repeat(256);
        for (String path : new String[]{"/events", "/events/" + id}) {
            for (String body : new String[]{"{}", "{\"name\":\"  \"}", "{\"name\":\"" + tooLong + "\"}",
                    "{\"name\":\"P\",\"description\":\"" + tooLong + "\"}"}) {
                assertThat(send("POST", path, token, body).statusCode()).as(path + " " + body).isEqualTo(400);
            }
        }
        assertThat(eventRepo.count()).isEqualTo(1);
    }

    @Test
    void badLoginIsRejected() throws Exception {
        register("a@example.com");
        assertThat(login("a@example.com", "wrongpassword").statusCode()).isEqualTo(401);
        assertThat(login("nobody@example.com", "password123").statusCode()).isEqualTo(401);
    }

    @Test
    void invalidOrDuplicateRegistrationIsRejected() throws Exception {
        register("a@example.com");
        assertThat(send("POST", "/auth/register", null,
                "{\"name\":\"B\",\"email\":\"A@example.com\",\"password\":\"password123\"}").statusCode()).isEqualTo(409);
        assertThat(send("POST", "/auth/register", null,
                "{\"name\":\"B\",\"email\":\"not-an-email\",\"password\":\"password123\"}").statusCode()).isEqualTo(400);
        assertThat(send("POST", "/auth/register", null,
                "{\"name\":\"B\",\"email\":\"b@example.com\",\"password\":\"short\"}").statusCode()).isEqualTo(400);
        assertThat(send("POST", "/auth/register", null,
                "{\"name\":\"B\",\"email\":\"b@example.com\",\"password\":\"" + "\u00e9".repeat(40) + "\"}").statusCode()).isEqualTo(400);
    }

    @Test
    void protectedEndpointsNeedAValidToken() throws Exception {
        String id = register("a@example.com");
        assertThat(send("GET", "/user", null, null).statusCode()).isEqualTo(401);
        assertThat(send("GET", "/events", null, null).statusCode()).isEqualTo(401);
        assertThat(send("POST", "/user", null, "{}").statusCode()).isEqualTo(401);
        assertThat(send("GET", "/user", token("a@example.com") + "x", null).statusCode()).isEqualTo(401);

        Instant past = Instant.now().minusSeconds(7200);
        String expired = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder().subject(id).issuedAt(past).expiresAt(past.plusSeconds(3600)).build()
        )).getTokenValue();
        assertThat(send("GET", "/user", expired, null).statusCode()).isEqualTo(401);
    }

    @Test
    void usersCanOnlyChangeTheirOwnAccount() throws Exception {
        String a = register("a@example.com");
        String b = register("b@example.com");
        String token = token("a@example.com");
        String update = "{\"name\":\"New\",\"email\":\"new@example.com\"}";

        assertThat(send("POST", "/user/" + b, token, update).statusCode()).isEqualTo(403);
        assertThat(send("DELETE", "/user/" + b, token, null).statusCode()).isEqualTo(403);
        assertThat(send("POST", "/user/" + a, token,
                "{\"name\":\"New\",\"email\":\"b@example.com\"}").statusCode()).isEqualTo(409);

        assertThat(send("POST", "/user/" + a, token, update).statusCode()).isEqualTo(200);
        assertThat(login("new@example.com", "password123").statusCode()).isEqualTo(200);
        assertThat(send("DELETE", "/user/" + a, token, null).statusCode()).isEqualTo(200);
        assertThat(userRepo.count()).isEqualTo(1);
    }

    @Test
    void eventsWorkWithAToken() throws Exception {
        register("a@example.com");
        String token = token("a@example.com");
        HttpResponse<String> created = send("POST", "/events", token, "{\"name\":\"Party\",\"description\":\"Fun\"}");
        assertThat(created.statusCode()).isEqualTo(201);
        String id = JsonPath.read(created.body(), "$.id");
        assertThat(send("GET", "/events/" + id, token, null).statusCode()).isEqualTo(200);
        assertThat(send("POST", "/events/" + id, token, "{\"name\":\"P2\",\"description\":\"F\"}").statusCode()).isEqualTo(200);
        assertThat(send("DELETE", "/events/" + id, token, null).statusCode()).isEqualTo(200);
    }
}

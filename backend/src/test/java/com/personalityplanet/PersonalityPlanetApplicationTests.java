package com.personalityplanet;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.personalityplanet.entity.AppUser;
import com.personalityplanet.mapper.AppUserMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.ObjectMapper;

@Import(PersonalityPlanetApplicationTests.TestRoutes.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:login;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.sql.init.schema-locations=classpath:schema-h2.sql"
})
class PersonalityPlanetApplicationTests {
    @LocalServerPort int port;
    @Autowired AppUserMapper users;
    @Autowired PasswordEncoder passwords;
    @Autowired ObjectMapper json;
    private HttpClient http;

    @RestController
    static class TestRoutes {
        @GetMapping({"/api/admin/test", "/api/editor/test"})
        String sample() {
            return "ok";
        }
    }

    @BeforeAll
    void addUser() {
        insertUser("test_user", "test@example.com", AppUser.Role.USER);
        insertUser("test_editor", "editor@example.com", AppUser.Role.EDITOR);
        insertUser("test_admin", "admin@example.com", AppUser.Role.ADMIN);
    }

    private void insertUser(String username, String email, AppUser.Role role) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setRole(role);
        user.setPasswordHash(new BCryptPasswordEncoder(4).encode("test-password"));
        assertThat(users.insert(user)).isEqualTo(1);
    }

    @BeforeEach
    void startClient() {
        http = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    }

    @Test
    void usernameLoginCreatesSessionAndLogoutEndsIt() throws Exception {
        assertThat(request("me", null).statusCode()).isEqualTo(401);
        var result = login("test_user", "test-password");
        assertThat(result.statusCode()).isEqualTo(200);
        assertThat(result.body()).contains("test_user").doesNotContain("password", "$2");
        assertThat(result.headers().firstValue("set-cookie").orElseThrow()).contains("HttpOnly", "SameSite=Lax");
        assertThat(request("me", null).body()).isEqualTo(result.body());
        assertThat(request("logout", "{}").statusCode()).isEqualTo(204);
        assertThat(request("me", null).statusCode()).isEqualTo(401);
    }

    @Test
    void emailIdentifiesTheSameUser() throws Exception {
        var result = login("test@example.com", "test-password");
        assertThat(result.statusCode()).isEqualTo(200);
        assertThat(result.body()).contains("test_user");
    }

    @Test
    void failedAndInvalidLoginsDoNotCreateSessions() throws Exception {
        var wrong = login("test_user", "wrong");
        var unknown = login("unknown", "wrong");
        assertThat(wrong.statusCode()).isEqualTo(401);
        assertThat(unknown.statusCode()).isEqualTo(401);
        assertThat(unknown.body()).isEqualTo(wrong.body());
        assertThat(request("login", "{}").statusCode()).isEqualTo(400);
        assertThat(login("test_user", "x".repeat(73)).statusCode()).isEqualTo(400);
        assertThat(request("me", null).statusCode()).isEqualTo(401);
    }

    @Test
    void registerStoresHashAndEnablesBothLoginMethods() throws Exception {
        var result = register("  new_user  ", "New@Example.COM ", "TestPlanet42", true);
        assertThat(result.statusCode()).isEqualTo(201);
        assertThat(result.body()).doesNotContain("password", "TestPlanet42", "$2");
        var user = json.readTree(result.body()).path("data");
        assertThat(user.path("username").asString()).isEqualTo("new_user");
        assertThat(user.path("email").asString()).isEqualTo("new@example.com");
        assertThat(user.path("role").asString()).isEqualTo("USER");
        var saved = users.selectById(user.path("id").asLong());
        assertThat(saved.getRole()).isEqualTo(AppUser.Role.USER);
        assertThat(passwords.matches("TestPlanet42", saved.getPasswordHash())).isTrue();
        assertThat(request("me", null).statusCode()).isEqualTo(401);
        assertThat(login("new_user", "TestPlanet42").body()).isEqualTo(result.body());
        assertThat(request("logout", "{}").statusCode()).isEqualTo(204);
        assertThat(login("new@example.com", "TestPlanet42").body()).isEqualTo(result.body());
    }

    @Test
    void rejectsDuplicateUsernameOrEmail() throws Exception {
        var sameName = register("test_user", "unique@example.com", "TestPlanet42", true);
        var sameEmail = register("unique_user", "TEST@example.com", "TestPlanet42", true);
        assertThat(sameName.statusCode()).isEqualTo(409);
        assertThat(sameEmail.statusCode()).isEqualTo(409);
        assertThat(sameName.body()).isEqualTo(sameEmail.body()).contains("ACCOUNT_CONFLICT");
    }

    @Test
    void rejectsInvalidRegistration() throws Exception {
        assertThat(register("bad", "valid@example.com", "Password12", true).statusCode()).isEqualTo(400);
        assertThat(register("valid", "wrong@", "Password12", true).statusCode()).isEqualTo(400);
        for (String pw : new String[] {"weak", "onlyletters", "has space1", "A1" + "星".repeat(24)}) {
            assertThat(register("valid", "valid@example.com", pw, true).statusCode()).isEqualTo(400);
        }
        assertThat(register("valid", "valid@example.com", "Password12", false).statusCode()).isEqualTo(400);
        assertThat(request("register", "{}").statusCode()).isEqualTo(400);
    }

    @Test
    void postsRequireCsrfToken() throws Exception {
        var post = endpoint("/api/auth/register").header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{}")).build();
        var response = http.send(post, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.body()).contains("CSRF_INVALID");
    }

    @Test
    void enforcesRoleBoundaries() throws Exception {
        assertThat(get("/api/editor/test").statusCode()).isEqualTo(401);
        assertThat(login("test_user", "test-password").statusCode()).isEqualTo(200);
        assertThat(get("/api/editor/test").statusCode()).isEqualTo(403);
        assertThat(get("/api/admin/test").statusCode()).isEqualTo(403);
        assertThat(login("test_editor", "test-password").statusCode()).isEqualTo(200);
        assertThat(get("/api/editor/test").statusCode()).isEqualTo(200);
        assertThat(get("/api/admin/test").statusCode()).isEqualTo(403);
        assertThat(login("test_admin", "test-password").statusCode()).isEqualTo(200);
        assertThat(get("/api/editor/test").statusCode()).isEqualTo(200);
        assertThat(get("/api/admin/test").statusCode()).isEqualTo(200);
    }

    private HttpResponse<String> register(String username, String email, String password, boolean agreement)
            throws Exception {
        return request("register", """
                {"username":"%s","email":"%s","password":"%s","agreement":%b}
                """.formatted(username, email, password, agreement));
    }

    private HttpResponse<String> login(String identifier, String password) throws Exception {
        return request("login", """
                {"identifier":"%s","password":"%s"}
                """.formatted(identifier, password));
    }

    private HttpResponse<String> request(String path, String body) throws Exception {
        if (body == null) return get("/api/auth/" + path);
        var csrf = json.readTree(get("/api/auth/csrf").body()).path("data");
        var post = endpoint("/api/auth/" + path)
                .header("Content-Type", "application/json")
                .header(csrf.path("headerName").asString(), csrf.path("token").asString())
                .POST(HttpRequest.BodyPublishers.ofString(body));
        return http.send(post.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path) throws Exception {
        return http.send(endpoint(path).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder endpoint(String path) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path));
    }
}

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
        "spring.sql.init.schema-locations=classpath:schema-h2.sql,classpath:onboarding.sql,classpath:personal-info.sql"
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

    private tools.jackson.databind.JsonNode payload(HttpResponse<String> response) throws Exception {
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        return json.readTree(response.body()).path("data");
    }

    @Test
    void skipAndManualChoicePersistAcrossSessions() throws Exception {
        String me = "/api/users/me";
        assertThat(get(me).statusCode()).isEqualTo(401);
        insertUser("skip_user", "skip@example.com", AppUser.Role.USER);
        login("skip_user", "test-password");
        assertThat(payload(get(me)).path("state").asString()).isEqualTo("NEW");
        payload(request(me + "/onboarding", "{\"revision\":0}"));
        startClient();
        login("skip_user", "test-password");
        assertThat(payload(get(me)).path("state").asString()).isEqualTo("SKIPPED");
        var manual = me + "/personality";
        assertThat(request(manual, "{\"revision\":1,\"type\":\"XXXX\"}").statusCode()).isEqualTo(400);
        payload(request(manual, "{\"revision\":1,\"type\":\"ENFP\"}"));
        assertThat(request(manual, "{\"revision\":1,\"type\":\"INFP\"}").statusCode()).isEqualTo(409);
        startClient();
        login("skip_user", "test-password");
        assertThat(get(me).body()).contains("ACTIVE", "ENFP", "MANUAL").doesNotContain("dimensions");
        payload(request(manual + "/clear", "{\"revision\":2}"));
        assertThat(get(me).body()).contains("SKIPPED").doesNotContain("ENFP", "MANUAL");
        login("test_editor", "test-password");
        assertThat(get(me).statusCode()).isEqualTo(403);
    }

    @Test
    void pendingResultMayBeDeferredAndDeclinedWithoutCreatingAType() throws Exception {
        insertUser("defer_user", "defer@example.com", AppUser.Role.USER);
        login("defer_user", "test-password");
        String me = "/api/users/me";
        var draft = payload(request("/api/assessments", "{}"));
        String path = "/api/assessments/" + draft.path("id").asLong();
        for (int number = 1; number <= 32; number++) {
            payload(request(path + "/answers", "{\"questionNo\":%d,\"optionNo\":3}".formatted(number)));
        }
        var result = payload(request(path + "/submit", "{}"));
        assertThat(result.path("profile").path("state").asString()).isEqualTo("PENDING");
        payload(request(me + "/onboarding", "{\"revision\":2}"));
        startClient();
        login("defer_user", "test-password");
        assertThat(get(me).body()).contains("SKIPPED", "PENDING");
        var resumed = payload(request("/api/assessments", "{}"));
        assertThat(resumed.path("id")).isEqualTo(draft.path("id"));
        assertThat(resumed.path("profile").path("state").asString()).isEqualTo("PENDING");
        assertThat(request(path + "/decision", "{\"revision\":2,\"adopt\":true,\"type\":\"INFJ\"}").statusCode())
                .isEqualTo(409);
        var declined = payload(request(path + "/decision", "{\"revision\":4,\"adopt\":false}"));
        assertThat(declined.path("state").asString()).isEqualTo("SKIPPED");
        assertThat(declined.path("type").isNull()).isTrue();
        assertThat(declined.path("progressId").isNull()).isTrue();
        assertThat(payload(get(path)).path("status").asString()).isEqualTo("DECLINED");
    }

    @Test
    void assessmentCanResumeAndOnlyItsOwnerCanConfirm() throws Exception {
        String path = "/api/assessments";
        insertUser("quiz_user", "quiz@example.com", AppUser.Role.USER);
        login("quiz_user", "test-password");
        var draft = payload(request(path, "{}"));
        assertThat(draft.path("questions").size()).isEqualTo(32);
        assertThat(draft.path("questions").get(1).path("questionNo").asInt()).isEqualTo(9);
        assertThat(draft.toString()).doesNotContain("aPole", "bPole", "rawScore", "axis");
        String quiz = path + "/" + draft.path("id").asLong();
        assertThat(request(quiz + "/answers", "{\"questionNo\":33,\"optionNo\":3}").statusCode()).isEqualTo(400);
        payload(request(quiz + "/answers", "{\"questionNo\":1,\"optionNo\":1}"));
        assertThat(request(quiz + "/submit", "{}").statusCode()).isEqualTo(400);
        payload(request("/api/users/me/onboarding", "{\"revision\":1}"));
        assertThat(get("/api/users/me").body()).contains("SKIPPED", "DRAFT");
        login("test_user", "test-password");
        assertThat(get(quiz).statusCode()).isEqualTo(404);
        assertThat(request(quiz + "/submit", "{}").statusCode()).isEqualTo(404);
        login("quiz_user", "test-password");
        var resumed = payload(request(path, "{}"));
        assertThat(resumed.path("id")).isEqualTo(draft.path("id"));
        assertThat(resumed.path("answers").path("1").asInt()).isEqualTo(1);
        // 方案附录的完整试算。第一题从 1 改为 5，仍应只有 32 个答案。
        int[] options = {5,2,4,3,5,4,5,2,4,3,5,2,2,1,3,2,4,1,3,4,4,3,4,3,4,4,3,1,3,2,2,3};
        for (int i = 0; i < options.length; i++) {
            payload(request(quiz + "/answers", "{\"questionNo\":%d,\"optionNo\":%d}".formatted(i+1, options[i])));
        }
        var result = payload(request(quiz + "/submit", "{}"));
        assertThat(result.path("suggestedType").asString()).isEqualTo("INF?");
        assertThat(result.path("profile").path("state").asString()).isEqualTo("PENDING");
        assertThat(result.path("answers").size()).isEqualTo(32);
        for (int i = 0; i < 4; i++) {
            var dimension = result.path("dimensions").get(i);
            assertThat(dimension.path("score").asInt()).isEqualTo(8 - i*2);
            assertThat(dimension.path("secondPercent").asInt()).isEqualTo(new int[]{75,69,63,56}[i]);
        }
        assertThat(payload(request(quiz + "/submit", "{}"))).isEqualTo(result);
        assertThat(request(quiz + "/answers", "{\"questionNo\":1,\"optionNo\":1}").statusCode()).isEqualTo(409);
        String decision = "{\"revision\":4,\"adopt\":true,\"type\":\"INFP\"}";
        assertThat(request(quiz + "/decision", decision.replace("INFP","INF?")).statusCode()).isEqualTo(400);
        assertThat(payload(request(quiz + "/decision", decision)).path("source").asString()).isEqualTo("QUIZ");
        assertThat(request(quiz + "/decision", decision).statusCode()).isEqualTo(409);
        assertThat(get("/api/users/me").body()).contains("ACTIVE", "INFP");

        var retest = payload(request(path, "{}"));
        assertThat(retest.path("profile").path("state").asString()).isEqualTo("ACTIVE");
        String second = path + "/" + retest.path("id").asLong();
        for (int i = 1; i <= 32; i++) {
            payload(request(second + "/answers", "{\"questionNo\":%d,\"optionNo\":3}".formatted(i)));
        }
        assertThat(payload(request(second + "/submit", "{}")).path("suggestedType").asString()).isEqualTo("????");
        payload(request(second + "/decision", "{\"revision\":7,\"adopt\":false}"));
        assertThat(get("/api/users/me").body()).contains("ACTIVE", "INFP", "QUIZ");
    }

    @Test
    void personalInfoPersistsSeparatelyFromPersonalityAndIsPrivate() throws Exception {
        String path = "/api/users/me/details";
        assertThat(get(path).statusCode()).isEqualTo(401);
        insertUser("info_one", "info_one@example.com", AppUser.Role.USER);
        insertUser("info_two", "info_two@example.com", AppUser.Role.USER);
        login("info_one", "test-password");
        var initial = payload(get(path));
        assertThat(initial.path("info").path("revision").asLong()).isZero();
        assertThat(initial.path("interestOptions").toString()).contains("摄影");
        var input = """
                {"revision":0,"nickname":"  星野  ","avatar":"sea","gender":"女","birthday":"2002-12-15",
                 "bio":"喜欢日落和散步","interests":["电影","摄影"],"goals":["结识朋友"]}
                """;
        var first = payload(request(path, input));
        assertThat(first.path("info").path("nickname").asString()).isEqualTo("星野");
        assertThat(request(path, input).statusCode()).isEqualTo(409);
        assertThat(payload(get("/api/users/me")).path("state").asString()).isEqualTo("NEW");
        payload(request("/api/users/me/personality", "{\"type\":\"ENFP\",\"revision\":0}"));
        startClient();
        login("info_one", "test-password");
        assertThat(payload(get(path))).isEqualTo(first);
        String update = input.replace("\"revision\":0", "\"revision\":1").replace("\"2002-12-15\"", "null")
                .replace("\"电影\",\"摄影\"", "");
        payload(request(path, update));
        var updated = payload(get(path)).path("info");
        assertThat(updated.path("birthday").isNull()).isTrue();
        assertThat(updated.path("interests").size()).isZero();
        assertThat(payload(get("/api/users/me")).path("type").asString()).isEqualTo("ENFP");
        login("info_two", "test-password");
        assertThat(payload(get(path))).isEqualTo(initial);
        login("test_admin", "test-password");
        assertThat(get(path).statusCode()).isEqualTo(403);
    }

    @Test
    void personalInfoValidatesTagsDatesAndAvatar() throws Exception {
        String path = "/api/users/me/details";
        insertUser("info_test", "info_test@example.com", AppUser.Role.USER);
        login("info_test", "test-password");
        var input = """
                {"revision":0,"nickname":"测试昵称","avatar":"sea","gender":"未填写","birthday":null,
                 "bio":"","interests":["电影"],"goals":[]}
                """;
        for (String invalid : new String[]{input.replace("测试昵称", "  "), input.replace("null", "\"2999-01-01\""),
                input.replace("电影", "无效标签"), input.replace("电影", "电影\",\"电影"),
                input.replace("sea", "data:image/jpeg;base64,QUJD"), input.replace("sea", "https://example.org/1")}) {
            assertThat(request(path, invalid).statusCode()).isEqualTo(400);
        }
        var image = new java.awt.image.BufferedImage(64, 64, java.awt.image.BufferedImage.TYPE_INT_RGB);
        var bytes = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(image, "jpeg", bytes);
        var photo = "data:image/jpeg;base64," + java.util.Base64.getEncoder().encodeToString(bytes.toByteArray());
        var result = payload(request(path, input.replace("sea", photo)));
        assertThat(result.path("info").path("avatar").asString()).startsWith("data:image/jpeg;base64,");
        assertThat(payload(get(path))).isEqualTo(result);
    }

    private HttpResponse<String> changePassword(String current, String replacement, String confirmation) throws Exception {
        return request("password", json.writeValueAsString(java.util.Map.of(
                "currentPassword", current, "newPassword", replacement, "confirmation", confirmation)));
    }

    @Test
    void changeRequiresCurrentPasswordAndRegistrationRules() throws Exception {
        String old = "VerifyPlanet42", next = "NewPlanet2026";
        assertThat(changePassword(old, next, next).statusCode()).isEqualTo(401);
        register("verify_pass", "verify_pass@example.com", old, true);
        login("verify_pass", old);
        var noCsrf = endpoint("/api/auth/password").header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{}")).build();
        assertThat(http.send(noCsrf, HttpResponse.BodyHandlers.ofString()).statusCode()).isEqualTo(403);
        var wrong = changePassword("wrong", next, next);
        assertThat(wrong.statusCode()).isEqualTo(400);
        assertThat(wrong.body()).contains("CURRENT_PASSWORD_INVALID").doesNotContain(old, next);
        for (String invalid : new String[]{old, "weak", "noDigitsHere", "only 123", "a2" + "星".repeat(24)}) {
            assertThat(changePassword(old, invalid, invalid).statusCode()).isEqualTo(400);
        }
        assertThat(changePassword(old, next, "Different123").statusCode()).isEqualTo(400);
        assertThat(request("password", "{}").statusCode()).isEqualTo(400);
        assertThat(request("me", null).statusCode()).isEqualTo(200);
        assertThat(login("verify_pass", old).statusCode()).isEqualTo(200);
    }

    @Test
    void changedPasswordRevokesSessionsAndKeepsProfileAndOtherAccounts() throws Exception {
        String username = "rotate_pass", mail = "rotate_pass@example.com";
        String old = "Planet2026Old", next = "Planet2026Updated";
        var registration = register(username, mail, old, true);
        long id = json.readTree(registration.body()).path("data").path("id").asLong();
        login(username, old);
        payload(request("/api/users/me/personality", "{\"revision\":0,\"type\":\"ENTP\"}"));
        HttpClient first = http;
        startClient();
        login("test_user", "test-password");
        HttpClient unrelated = http;
        startClient();
        login(mail, old);
        assertThat(payload(request("sessions", null)).path("others").asInt()).isEqualTo(1);
        assertThat(changePassword(old, next, next).statusCode()).isEqualTo(204);
        assertThat(request("me", null).statusCode()).isEqualTo(401);
        http = first;
        assertThat(get("/api/users/me").statusCode()).isEqualTo(401);
        http = unrelated;
        assertThat(request("me", null).statusCode()).isEqualTo(200);
        var account = users.selectById(id);
        assertThat(account.getPasswordHash()).isNotEqualTo(next).startsWith("$2");
        assertThat(passwords.matches(next, account.getPasswordHash())).isTrue();
        startClient();
        assertThat(login(username, old).statusCode()).isEqualTo(401);
        assertThat(login(mail, next).statusCode()).isEqualTo(200);
        assertThat(payload(get("/api/users/me")).path("type").asString()).isEqualTo("ENTP");
        assertThat(login(username, next).statusCode()).isEqualTo(200);
        assertThat(payload(request("sessions", null)).path("others").asInt()).isZero();
    }

    @Test
    void signOutOthersKeepsThisSessionAndCleansUpLoggedOutSessions() throws Exception {
        insertUser("active_user", "active@example.com", AppUser.Role.USER);
        login("active_user", "test-password");
        HttpClient first = http;
        startClient();
        login("active_user", "test-password");
        assertThat(payload(request("sessions/logout-others", "{}")).path("ended").asInt()).isEqualTo(1);
        assertThat(request("me", null).statusCode()).isEqualTo(200);
        var current = http;
        http = first;
        assertThat(request("me", null).statusCode()).isEqualTo(401);
        login("active_user", "test-password");
        assertThat(request("logout", "{}").statusCode()).isEqualTo(204);
        http = current;
        assertThat(payload(request("sessions", null)).path("others").asInt()).isZero();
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
        var post = endpoint(path.startsWith("/") ? path : "/api/auth/" + path)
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

package com.personalityplanet.auth;

import java.util.Map;

import com.personalityplanet.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class AuthController {
    private final AuthService auth;
    private final AuthenticationManager manager;
    private final SecurityContextRepository contexts;
    private final SessionRegistry sessions;

    AuthController(AuthService auth, AuthenticationManager manager, SecurityContextRepository contexts,
                   SessionRegistry sessions) {
        this.auth = auth;
        this.manager = manager;
        this.contexts = contexts;
        this.sessions = sessions;
    }

    record LoginRequest(
            @NotBlank(message = "请输入账号或邮箱") @Size(max = 254, message = "请检查账号或邮箱长度")
            String identifier,
            @NotBlank(message = "请输入密码") String password) {
        @AssertTrue(message = "请检查密码长度")
        public boolean isPasswordWithinLimit() {
            return PasswordPolicy.BcryptLength.withinLimit(password);
        }
    }

    @GetMapping("/csrf")
    ApiResponse<Map<String, String>> csrf(CsrfToken token) {
        return ApiResponse.ok(Map.of("headerName", token.getHeaderName(), "token", token.getToken()));
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<SessionUser> register(@Valid @RequestBody Registration input) {
        return ApiResponse.ok(auth.register(input));
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    ApiResponse<SessionUser> login(@Valid @RequestBody LoginRequest input, HttpServletRequest request,
                                   HttpServletResponse response) {
        var authenticated = manager.authenticate(UsernamePasswordAuthenticationToken
                .unauthenticated(input.identifier().strip(), input.password()));
        var principal = (AuthService.AccountDetails) authenticated.getPrincipal();

        // Start a fresh session only after authentication succeeds.
        var previous = request.getSession(false);
        if (previous != null) previous.invalidate();
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authenticated);
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
        sessions.registerNewSession(request.getSession().getId(), principal);
        return ApiResponse.ok(principal.user);
    }

    @PostMapping(value = "/password", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ApiResponse<Void>> changePassword(@AuthenticationPrincipal AuthService.AccountDetails principal,
            @Valid @RequestBody PasswordChange input, HttpServletRequest request, HttpServletResponse response) {
        if (!auth.changePassword(principal.accountId(), input)) {
            return ResponseEntity.badRequest().body(ApiResponse.error("CURRENT_PASSWORD_INVALID", "当前密码不正确，请重新输入。"));
        }
        // 事务提交后才撤销会话。其他浏览器在下一次请求时由 ConcurrentSessionFilter 拦截。
        sessions.getAllSessions(principal, false).forEach(SessionInformation::expireNow);
        new SecurityContextLogoutHandler().logout(request, response, SecurityContextHolder.getContext().getAuthentication());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sessions")
    ApiResponse<Map<String, Long>> sessionCount(@AuthenticationPrincipal AuthService.AccountDetails principal,
                                                HttpServletRequest request) {
        String current = request.getSession().getId();
        long others = sessions.getAllSessions(principal, false).stream()
                .filter(s -> !s.getSessionId().equals(current)).count();
        return ApiResponse.ok(Map.of("others", others));
    }

    @PostMapping("/sessions/logout-others")
    ApiResponse<Map<String, Integer>> logoutOthers(@AuthenticationPrincipal AuthService.AccountDetails principal,
                                                   HttpServletRequest request) {
        String current = request.getSession().getId();
        var others = sessions.getAllSessions(principal, false).stream()
                .filter(s -> !s.getSessionId().equals(current)).toList();
        others.forEach(SessionInformation::expireNow);
        return ApiResponse.ok(Map.of("ended", others.size()));
    }

    @GetMapping("/me")
    ApiResponse<SessionUser> me(@AuthenticationPrincipal AuthService.AccountDetails principal) {
        return ApiResponse.ok(principal.user);
    }
}

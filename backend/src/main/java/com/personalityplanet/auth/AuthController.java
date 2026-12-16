package com.personalityplanet.auth;

import java.nio.charset.StandardCharsets;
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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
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

    AuthController(AuthService auth, AuthenticationManager manager, SecurityContextRepository contexts) {
        this.auth = auth;
        this.manager = manager;
        this.contexts = contexts;
    }

    record LoginRequest(
            @NotBlank(message = "请输入账号或邮箱") @Size(max = 254, message = "请检查账号或邮箱长度")
            String identifier,
            @NotBlank(message = "请输入密码") String password) {
        @AssertTrue(message = "请检查密码长度")
        public boolean isPasswordWithinLimit() {
            return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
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
        return ApiResponse.ok(principal.user);
    }

    @GetMapping("/me")
    ApiResponse<SessionUser> me(@AuthenticationPrincipal AuthService.AccountDetails principal) {
        return ApiResponse.ok(principal.user);
    }
}

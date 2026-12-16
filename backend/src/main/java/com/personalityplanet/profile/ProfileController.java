package com.personalityplanet.profile;

import com.personalityplanet.auth.AccountPrincipal;
import com.personalityplanet.common.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
class ProfileController {
    private final ProfileService service;

    ProfileController(ProfileService service) {
        this.service = service;
    }

    record Skip(@NotNull Long revision) {}
    record Choice(@NotNull Long revision, @NotNull String type) {}

    @GetMapping
    ApiResponse<ProfileService.Summary> read(@AuthenticationPrincipal AccountPrincipal account) {
        return ApiResponse.ok(service.read(account.accountId()));
    }

    @PostMapping("/onboarding")
    ApiResponse<ProfileService.Summary> skip(@AuthenticationPrincipal AccountPrincipal account,
                                             @Valid @RequestBody Skip request) {
        return ApiResponse.ok(service.skip(account.accountId(), request.revision()));
    }

    @PostMapping("/personality/clear")
    ApiResponse<ProfileService.Summary> clear(@AuthenticationPrincipal AccountPrincipal account,
                                              @Valid @RequestBody Skip request) {
        return ApiResponse.ok(service.clear(account.accountId(), request.revision()));
    }

    @PostMapping("/personality")
    ApiResponse<ProfileService.Summary> manual(@AuthenticationPrincipal AccountPrincipal account,
                                               @Valid @RequestBody Choice request) {
        return ApiResponse.ok(service.manual(account.accountId(), request.revision(), request.type()));
    }
}

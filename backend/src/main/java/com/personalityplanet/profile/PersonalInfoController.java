package com.personalityplanet.profile;

import com.personalityplanet.auth.AccountPrincipal;
import com.personalityplanet.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me/details")
class PersonalInfoController {
    private final PersonalInfoService service;

    PersonalInfoController(PersonalInfoService service) {
        this.service = service;
    }

    @GetMapping
    ApiResponse<PersonalInfoService.Details> read(@AuthenticationPrincipal AccountPrincipal account) {
        return ApiResponse.ok(service.read(account.accountId()));
    }

    @PostMapping
    ApiResponse<PersonalInfoService.Details> save(@AuthenticationPrincipal AccountPrincipal account,
                                                 @Valid @RequestBody PersonalInfoService.Form input) {
        return ApiResponse.ok(service.save(account.accountId(), input));
    }
}

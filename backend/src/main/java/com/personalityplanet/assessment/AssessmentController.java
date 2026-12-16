package com.personalityplanet.assessment;

import com.personalityplanet.auth.AccountPrincipal;
import com.personalityplanet.common.ApiResponse;
import com.personalityplanet.profile.ProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assessments")
class AssessmentController {
    private final AssessmentService service;

    AssessmentController(AssessmentService service) {
        this.service = service;
    }

    record Answer(@NotNull Integer questionNo, @NotNull Integer optionNo) {}
    record Decision(@NotNull Long revision, @NotNull Boolean adopt, String type) {}

    @PostMapping
    ApiResponse<AssessmentService.Detail> start(@AuthenticationPrincipal AccountPrincipal account) {
        return ApiResponse.ok(service.start(account.accountId()));
    }

    @GetMapping("/{id}")
    ApiResponse<AssessmentService.Detail> read(@AuthenticationPrincipal AccountPrincipal account, @PathVariable long id) {
        return ApiResponse.ok(service.read(account.accountId(), id));
    }

    @PostMapping("/{id}/answers")
    ApiResponse<Integer> answer(@AuthenticationPrincipal AccountPrincipal account, @PathVariable long id,
                                 @Valid @RequestBody Answer input) {
        return ApiResponse.ok(service.answer(account.accountId(), id, input.questionNo(), input.optionNo()));
    }

    @PostMapping("/{id}/submit")
    ApiResponse<AssessmentService.Detail> submit(@AuthenticationPrincipal AccountPrincipal account, @PathVariable long id) {
        return ApiResponse.ok(service.submit(account.accountId(), id));
    }

    @PostMapping("/{id}/decision")
    ApiResponse<ProfileService.Summary> decide(@AuthenticationPrincipal AccountPrincipal account, @PathVariable long id,
                                              @Valid @RequestBody Decision input) {
        return ApiResponse.ok(service.decide(account.accountId(), id, input.revision(), input.adopt(), input.type()));
    }
}

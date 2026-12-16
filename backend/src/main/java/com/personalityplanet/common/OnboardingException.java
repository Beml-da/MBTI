package com.personalityplanet.common;

import org.springframework.http.HttpStatus;

public class OnboardingException extends RuntimeException {
    public final HttpStatus status;

    public OnboardingException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static OnboardingException conflict() {
        return new OnboardingException(HttpStatus.CONFLICT, "档案或问卷已更新，请刷新后再试。");
    }
}

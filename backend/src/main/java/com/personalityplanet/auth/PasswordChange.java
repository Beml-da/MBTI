package com.personalityplanet.auth;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record PasswordChange(
        @NotBlank(message = "请输入当前密码") @Size(max = 72, message = "请检查当前密码长度")
        String currentPassword,
        @PasswordPolicy String newPassword,
        @NotBlank(message = "请再次输入新密码") @Size(max = 32, message = "请检查确认密码长度")
        String confirmation) {

    @AssertTrue(message = "请检查当前密码长度")
    public boolean isCurrentPasswordWithinLimit() {
        return PasswordPolicy.BcryptLength.withinLimit(currentPassword);
    }

    @AssertTrue(message = "两次输入的新密码不一致")
    public boolean isConfirmed() {
        return newPassword == null || newPassword.equals(confirmation);
    }

    @AssertTrue(message = "新密码不能与当前密码相同")
    public boolean isDifferent() {
        return newPassword == null || !newPassword.equals(currentPassword);
    }

    @Override
    public String toString() {
        return "PasswordChange[REDACTED]";
    }
}

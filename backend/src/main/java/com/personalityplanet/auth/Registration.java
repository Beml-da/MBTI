package com.personalityplanet.auth;

import java.util.Locale;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record Registration(
        @NotBlank(message = "请输入账号")
        @Pattern(regexp = "[a-zA-Z0-9_]{4,20}", message = "账号需要 4–20 位，只能包含字母、数字或下划线")
        String username,

        @NotBlank(message = "请输入邮箱")
        @Email(message = "请检查邮箱格式")
        @Pattern(regexp = "[^\\s@]+@[^\\s@]+\\.[^\\s@]+", message = "请检查邮箱格式")
        @Size(max = 254, message = "邮箱不能超过 254 位")
        String email,

        @PasswordPolicy String password,

        @AssertTrue(message = "请阅读并勾选用户协议和隐私政策")
        boolean agreement) {

    public Registration {
        username = username == null ? null : username.strip();
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

}

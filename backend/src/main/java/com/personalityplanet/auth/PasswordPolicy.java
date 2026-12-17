package com.personalityplanet.auth;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.nio.charset.StandardCharsets;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/** 注册与修改密码共用同一组规则。 */
@Target({FIELD, PARAMETER, RECORD_COMPONENT})
@Retention(RUNTIME)
@NotBlank(message = "请输入密码")
@Size(min = 8, max = 32, message = "密码需要 8–32 位字符")
@Pattern(regexp = "(?U)(?=.*[A-Za-z])(?=.*[0-9])\\S+", message = "密码需要包含字母和数字，不能包含空白")
@Constraint(validatedBy = PasswordPolicy.BcryptLength.class)
public @interface PasswordPolicy {
    String message() default "密码的 UTF-8 长度不能超过 72 字节";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class BcryptLength implements ConstraintValidator<PasswordPolicy, String> {
        static boolean withinLimit(String value) {
            return value == null || value.getBytes(StandardCharsets.UTF_8).length <= 72;
        }

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            return withinLimit(value);
        }
    }
}

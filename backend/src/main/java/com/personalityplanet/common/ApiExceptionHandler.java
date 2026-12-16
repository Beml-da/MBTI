package com.personalityplanet.common;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(OnboardingException.class)
    ResponseEntity<ApiResponse<Void>> onboarding(OnboardingException exception) {
        return error(exception.status, exception.status.name(), exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<Void>> invalidFields(MethodArgumentNotValidException exception) {
        var error = exception.getBindingResult().getFieldError();
        return error(HttpStatus.BAD_REQUEST, "INVALID_INPUT",
                error == null ? "请检查输入内容" : error.getDefaultMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiResponse<Void>> invalidJson() {
        return error(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "请检查请求格式");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    ResponseEntity<ApiResponse<Void>> duplicate() {
        return error(HttpStatus.CONFLICT, "ACCOUNT_CONFLICT", "账号或邮箱已被使用，请修改后再试");
    }

    @ExceptionHandler({
            DataAccessException.class,
            AuthenticationServiceException.class
    })
    ResponseEntity<ApiResponse<Void>> unavailable(Exception e) {

        // 打印异常类型
        System.err.println("异常类型：" + e.getClass().getName());

        // 打印异常信息
        System.err.println("异常信息：" + e.getMessage());

        // 打印完整异常堆栈
        e.printStackTrace();

        return error(
                HttpStatus.SERVICE_UNAVAILABLE,
                "SERVICE_UNAVAILABLE",
                "账号服务暂时不可用，请稍后再试"
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ApiResponse<Void>> loginFailed() {
        return error(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "账号或密码不正确，请重新输入");
    }

    private ResponseEntity<ApiResponse<Void>> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(ApiResponse.error(code, message));
    }
}

package com.aries.admin.common.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.aries.admin.common.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.stream.Collectors;

/**
 * 全局异常处理器（规范 9.1 模板：单体恒 200 + Result.code）
 *
 * <p>【强制】 禁止在处理器方法上加 {@code @ResponseStatus}（会改写 HTTP 状态，破坏 C1 裁决）。
 * 【强制】 权限/角色异常禁止回显所需权限码或角色名（规范 10.3 第 4 条）。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 1. 业务异常（可预期）
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 2. 未登录 / 登录过期（Sa-Token）
     */
    @ExceptionHandler(NotLoginException.class)
    public Result<Void> handleNotLogin(NotLoginException e) {
        log.warn("未登录: {}", e.getMessage());
        return Result.fail(401, "未登录或登录已过期");
    }

    /**
     * 3. 权限/角色不足（Sa-Token）——【强制】 禁止返回所需权限码/角色名，防止内部信息泄露
     */
    @ExceptionHandler({NotPermissionException.class, NotRoleException.class})
    public Result<Void> handleNoPermission(Exception e) {
        log.warn("权限不足: {}", e.getMessage());
        return Result.fail(403, "无权限");
    }

    /**
     * 4. @RequestBody 参数校验失败（@Valid 触发）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidBody(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(";"));
        log.warn("参数校验失败(body): {}", msg);
        return Result.fail(400, msg);
    }

    /**
     * 5. @RequestParam / @PathVariable 校验失败（@Validated 触发）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleValidParam(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(";"));
        log.warn("参数校验失败(param): {}", msg);
        return Result.fail(400, msg);
    }

    /**
     * 6. 表单参数校验失败
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBind(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(";"));
        log.warn("参数绑定失败: {}", msg);
        return Result.fail(400, msg);
    }

    /**
     * 7. 参数类型转换失败（如 ?id=abc 期望 Long）
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        String msg = String.format("参数 [%s] 类型错误", e.getName());
        log.warn("参数类型错误: {}", msg);
        return Result.fail(400, msg);
    }

    /**
     * 8. 缺少必填参数
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleMissingParam(MissingServletRequestParameterException e) {
        log.warn("缺少参数: {}", e.getParameterName());
        return Result.fail(400, "缺少必填参数: " + e.getParameterName());
    }

    /**
     * 9. 请求体 JSON 格式错误或不可读
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleNotReadable(HttpMessageNotReadableException e) {
        log.warn("请求体格式错误: {}", e.getMessage());
        return Result.fail(400, "请求体格式错误或为空");
    }

    /**
     * 10. HTTP 方法不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<Void> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.warn("方法不支持: {}", e.getMethod());
        return Result.fail(405, "请求方法不支持");
    }

    /**
     * 11. 文件上传超限
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> handleUploadExceed(MaxUploadSizeExceededException e) {
        log.warn("文件上传超限: {}", e.getMessage());
        return Result.fail(413, "上传文件过大");
    }

    /**
     * 12. 兜底异常（必须放最后）——【强制】 不向前端透出 e.getMessage()
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常, uri={}, method={}", request.getRequestURI(), request.getMethod(), e);
        return Result.fail(500, "系统繁忙，请稍后重试");
    }
}

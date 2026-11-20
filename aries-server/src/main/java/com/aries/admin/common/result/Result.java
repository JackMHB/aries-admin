package com.aries.admin.common.result;

import lombok.Data;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * 统一返回结果类（规范 9.1 决策 A 定稿）
 *
 * <p>字段契约：code / success / msg / data / encrypted / timestamp。
 * 【强制】 字段名统一为 {@code msg}，禁止 {@code message}；HTTP 状态恒为 200，成败由 code 表达。</p>
 *
 * @param <T> 数据类型
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 成功状态码 */
    public static final int SUCCESS_CODE = 200;

    /** 默认失败状态码 */
    public static final int ERROR_CODE = 500;

    /** 状态码（取值沿用 HTTP 语义分段，仅业务码，不改 HTTP 状态） */
    private int code;

    /** 是否成功：code == 200，便于前端与网关快速判定（字段显式命名，避免 isSuccess/getSuccess 双访问器歧义） */
    @JsonProperty("success")
    private Boolean success;

    /** 返回消息（【强制】 统一 msg，禁止 message） */
    private String msg;

    /** 返回数据 */
    private T data;

    /** 响应体是否加密（AES-GCM，规范 10.4.2）；未开启加密时为 null */
    private Boolean encrypted;

    /** 时间戳 */
    private long timestamp;

    private Result() {
        this.timestamp = System.currentTimeMillis();
    }

    private Result(int code, String msg, T data) {
        this.code = code;
        this.success = (code == SUCCESS_CODE);
        this.msg = msg;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功返回（无数据）
     *
     * @param <T> 泛型类型
     * @return Result
     */
    public static <T> Result<T> success() {
        return new Result<>(SUCCESS_CODE, "操作成功", null);
    }

    /**
     * 成功返回（带数据）
     *
     * @param data 数据
     * @param <T>  泛型类型
     * @return Result
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(SUCCESS_CODE, "操作成功", data);
    }

    /**
     * 成功返回（带消息和数据）
     *
     * @param msg  消息
     * @param data 数据
     * @param <T>  泛型类型
     * @return Result
     */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(SUCCESS_CODE, msg, data);
    }

    /**
     * 失败返回（默认消息）
     *
     * @param <T> 泛型类型
     * @return Result
     */
    public static <T> Result<T> error() {
        return new Result<>(ERROR_CODE, "操作失败", null);
    }

    /**
     * 失败返回（带消息）
     *
     * @param msg 错误消息
     * @param <T> 泛型类型
     * @return Result
     */
    public static <T> Result<T> error(String msg) {
        return new Result<>(ERROR_CODE, msg, null);
    }

    /**
     * 失败返回（带状态码和消息）
     *
     * @param code 状态码
     * @param msg  错误消息
     * @param <T>  泛型类型
     * @return Result
     */
    public static <T> Result<T> error(int code, String msg) {
        return new Result<>(code, msg, null);
    }

    /**
     * 失败返回（规范 9.1 别名，与 error 等价）
     *
     * @param code 状态码
     * @param msg  错误消息
     * @param <T>  泛型类型
     * @return Result
     */
    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }

    /**
     * 失败返回（默认 500）
     *
     * @param msg 错误消息
     * @param <T> 泛型类型
     * @return Result
     */
    public static <T> Result<T> fail(String msg) {
        return new Result<>(ERROR_CODE, msg, null);
    }

    /**
     * 自定义返回
     *
     * @param code 状态码
     * @param msg  消息
     * @param data 数据
     * @param <T>  泛型类型
     * @return Result
     */
    public static <T> Result<T> of(int code, String msg, T data) {
        return new Result<>(code, msg, data);
    }

    /**
     * 根据布尔值返回结果
     *
     * @param isSuccess 是否成功
     * @param <T>       泛型类型
     * @return Result
     */
    public static <T> Result<T> of(boolean isSuccess) {
        return isSuccess ? success() : error();
    }

    /**
     * 根据布尔值返回结果（带消息）
     *
     * @param isSuccess  是否成功
     * @param successMsg 成功消息
     * @param errorMsg   失败消息
     * @param <T>        泛型类型
     * @return Result
     */
    public static <T> Result<T> of(boolean isSuccess, String successMsg, String errorMsg) {
        return isSuccess ? success(successMsg, null) : error(errorMsg);
    }

    /**
     * 根据状态码枚举返回结果
     *
     * @param resultCode 状态码枚举
     * @param <T>        泛型类型
     * @return Result
     */
    public static <T> Result<T> of(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /**
     * 根据状态码枚举返回结果（带数据）
     *
     * @param resultCode 状态码枚举
     * @param data       数据
     * @param <T>        泛型类型
     * @return Result
     */
    public static <T> Result<T> of(ResultCode resultCode, T data) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), data);
    }

    /**
     * 判断是否成功
     *
     * @return 是否成功
     */
    @JSONField(serialize = false)
    @JsonIgnore
    public boolean isSuccess() {
        return this.code == SUCCESS_CODE;
    }

    /**
     * 判断是否失败
     *
     * @return 是否失败
     */
    @JSONField(serialize = false)
    @JsonIgnore
    public boolean isError() {
        return !isSuccess();
    }
}

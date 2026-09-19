package com.slimlog.common;

/**
 * 统一错误码：
 * 0     成功
 * 400xx 参数错误
 * 401xx 认证错误
 * 403xx 权限错误
 * 404xx 资源不存在
 * 409xx 业务冲突
 * 422xx 业务校验不通过
 * 429xx 限流
 * 500xx 系统错误
 */
public enum ErrorCode {

    SUCCESS(0, "操作成功"),

    /* 400xx 参数错误 */
    PARAM_ERROR(40000, "请求参数错误"),
    PARAM_MISSING(40001, "缺少必要参数"),
    PARAM_TYPE_ERROR(40002, "参数类型不匹配"),

    /* 401xx 认证错误 */
    UNAUTHORIZED(40100, "未登录或登录已过期"),
    TOKEN_INVALID(40101, "Token 无效"),
    TOKEN_EXPIRED(40102, "Token 已过期"),
    TOKEN_BLACKLISTED(40103, "Token 已被注销"),
    LOGIN_FAILED(40104, "用户名或密码错误"),
    ACCOUNT_DISABLED(40105, "账号已被禁用，请联系管理员"),

    /* 403xx 权限错误 */
    FORBIDDEN(40300, "无权限访问该资源"),
    ROLE_DENIED(40301, "当前角色无权执行该操作"),

    /* 404xx 资源不存在 */
    NOT_FOUND(40400, "请求的资源不存在"),
    USER_NOT_FOUND(40401, "用户不存在"),
    FOOD_NOT_FOUND(40402, "食物不存在"),
    RECORD_NOT_FOUND(40403, "记录不存在"),
    PROFILE_NOT_FOUND(40404, "请先完善个人基础信息"),
    EXERCISE_TYPE_NOT_FOUND(40405, "运动类型不存在"),
    TARGET_NOT_FOUND(40406, "尚未生成营养目标，请先完善基础信息"),

    /* 409xx 业务冲突 */
    USERNAME_EXISTS(40901, "用户名已被占用"),
    EMAIL_EXISTS(40902, "邮箱已被注册"),
    METRIC_DATE_EXISTS(40903, "该日期已有指标记录，请编辑而非新增"),
    CANNOT_DISABLE_SELF(40904, "不能禁用当前登录账号"),
    CANNOT_DELETE_ADMIN(40905, "不能删除内置管理员账号"),

    /* 422xx 业务校验不通过 */
    PROFILE_INCOMPLETE(42201, "基础信息不完整，无法计算"),
    TARGET_INVALID(42202, "目标参数不合法"),
    GOAL_NOT_SET(42203, "请先设定体重目标"),

    /* 429xx 限流 */
    RATE_LIMITED(42900, "请求过于频繁，请稍后再试"),
    LOGIN_TOO_FREQUENT(42901, "登录失败次数过多，请稍后再试"),

    /* 500xx 系统错误 */
    SYSTEM_ERROR(50000, "系统内部错误"),
    DATABASE_ERROR(50001, "数据库操作失败");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() { return code; }
    public String getMessage() { return message; }
}

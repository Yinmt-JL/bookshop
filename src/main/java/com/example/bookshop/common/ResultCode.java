package com.example.bookshop.common;

/**
 * 业务错误码。code 为接口返回码，httpStatus 为对应的 HTTP 状态码。
 */
public enum ResultCode {

    SUCCESS(0, "success", 200),

    PARAM_ERROR(40001, "参数校验失败", 400),
    USERNAME_EXISTS(40002, "用户名已存在", 400),
    BAD_CREDENTIALS(40102, "用户名或密码错误", 401),

    UNAUTHORIZED(40101, "未登录或登录已失效", 401),
    FORBIDDEN(40301, "无权限访问该资源", 403),
    ACCOUNT_DISABLED(40302, "账号已被禁用", 403),

    NOT_FOUND(40401, "资源不存在", 404),

    STOCK_SHORT(40901, "库存不足", 409),
    BALANCE_NOT_ENOUGH(40902, "余额不足", 409),
    CART_EMPTY(40903, "购物车为空", 409),

    SYSTEM_ERROR(50000, "系统内部错误", 500);

    private final int code;
    private final String message;
    private final int httpStatus;

    ResultCode(int code, String message, int httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}

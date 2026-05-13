package com.parking.common.response;

/**
 * 响应码枚举
 * 作用：定义系统统一的响应码和消息
 */
public enum ResultCode {

    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),
    /**
     * 失败
     */
    FAIL(500, "操作失败"),
    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),
    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权"),
    /**
     * 拒绝访问
     */
    FORBIDDEN(403, "拒绝访问"),
    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),
    /**
     * 系统错误
     */
    SYSTEM_ERROR(500, "系统错误"),
    /**
     * 服务繁忙
     */
    SERVICE_BUSY(503, "服务繁忙"),
    /**
     * 数据库操作错误
     */
    DATABASE_ERROR(504, "数据库操作错误"),
    /**
     * 业务逻辑错误
     */
    BUSINESS_ERROR(505, "业务逻辑错误");

    /**
     * 响应码
     */
    private final Integer code;

    /**
     * 响应消息
     */
    private final String message;

    /**
     * 构造方法
     * @param code 响应码
     * @param message 响应消息
     */
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 获取响应码
     * @return 响应码
     */
    public Integer getCode() {
        return code;
    }

    /**
     * 获取响应消息
     * @return 响应消息
     */
    public String getMessage() {
        return message;
    }
}

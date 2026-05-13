package com.parking.common.response;

import lombok.Data;

/**
 * 统一响应体类
 * 作用：这是分布式停车管理系统的统一API响应格式类，用于规范所有API接口的返回数据结构，确保系统的一致性和可维护性。
 * 核心技术：基于Java泛型实现，支持多种数据类型的响应；使用Lombok的@Data注解简化代码，自动生成getter和setter方法；采用静态工厂方法模式创建响应对象。
 * 结构设计：包含三个核心字段：code（响应状态码）、message（响应描述信息）、data（泛型响应数据）。提供了多种静态工厂方法，包括成功响应（带数据/无数据）和失败响应（自定义状态码和消息/使用ResultCode枚举），便于不同场景下的灵活使用。
 * 系统作用：作为系统的统一响应格式，Result类确保了所有API接口返回一致的数据结构，便于前端统一处理响应结果。它通过响应码和消息明确表示请求的处理结果，通过泛型支持各种类型的数据返回，提高了系统的灵活性和可扩展性。所有后端服务的控制器都使用此类作为返回类型，是前后端通信的重要桥梁。
 */
@Data
public class Result<T> {

    /**
     * 响应码
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 构造方法私有
     */
    private Result() {
    }

    /**
     * 成功响应
     * @param data 响应数据
     * @param <T> 数据类型
     * @return 统一响应体
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMessage(ResultCode.SUCCESS.getMessage());
        result.setData(data);
        return result;
    }

    /**
     * 成功响应，无数据
     * @param <T> 数据类型
     * @return 统一响应体
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 失败响应
     * @param code 响应码
     * @param message 响应消息
     * @param <T> 数据类型
     * @return 统一响应体
     */
    public static <T> Result<T> fail(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(null);
        return result;
    }

    /**
     * 失败响应，使用默认消息
     * @param code 响应码
     * @param <T> 数据类型
     * @return 统一响应体
     */
    public static <T> Result<T> fail(ResultCode code) {
        return fail(code.getCode(), code.getMessage());
    }

    /**
     * 失败响应，自定义消息
     * @param code 响应码
     * @param message 自定义消息
     * @param <T> 数据类型
     * @return 统一响应体
     */
    public static <T> Result<T> fail(ResultCode code, String message) {
        return fail(code.getCode(), message);
    }
}

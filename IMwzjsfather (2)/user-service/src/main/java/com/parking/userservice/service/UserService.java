package com.parking.userservice.service;

import com.parking.common.entity.User;

import java.util.List;

/**
 * 用户服务接口
 * 作用：定义用户服务的业务逻辑方法
 */
public interface UserService {

    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册后的用户信息
     */
    User register(User user);

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功的用户信息
     */
    User login(String username, String password);

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    User findById(Long id);

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    User findByUsername(String username);

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 更新后的用户信息
     */
    User update(User user);

    /**
     * 删除用户
     * @param id 用户ID
     */
    void deleteById(Long id);

    /**
     * 获取所有用户
     * @return 用户列表
     */
    List<User> findAll();

    /**
     * 更新用户状态
     * @param id 用户ID
     * @param status 状态：1-启用，0-禁用
     * @return 更新后的用户信息
     */
    User updateStatus(Long id, Integer status);
}

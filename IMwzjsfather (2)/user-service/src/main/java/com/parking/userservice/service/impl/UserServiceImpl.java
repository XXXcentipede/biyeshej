package com.parking.userservice.service.impl;

import com.parking.common.entity.User;
import com.parking.userservice.repository.UserRepository;
import com.parking.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 用户服务实现类
 * 作用：这是分布式停车管理系统的用户服务业务层实现，负责处理所有与用户相关的核心业务逻辑，包括用户注册、登录、信息管理等。
 * 核心技术：基于Spring Boot 2.7.15框架，使用Spring Service注解声明业务组件；集成Spring Security的BCryptPasswordEncoder进行密码加密；使用Spring Data JPA进行数据访问；采用@Transactional注解管理事务。
 * 结构设计：实现了UserService接口，包含用户注册、登录、查询、更新、删除、状态管理等核心业务方法。在注册过程中实现了用户名唯一性检查、密码加密、默认角色和状态设置；在登录过程中实现了用户名验证、密码匹配和用户状态检查。
 * 系统作用：作为用户服务的业务逻辑核心，该类封装了复杂的业务规则，确保用户数据的安全性和完整性。它协调了数据访问层和控制器层，实现了用户管理的完整业务流程，为系统提供了可靠的用户认证和授权基础。通过密码加密、角色管理和状态控制，确保了系统的安全性和可用性。
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * 密码加密器
     */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public User register(User user) {
        // 检查用户名长度
        if (user.getUsername() == null || user.getUsername().length() < 2 || user.getUsername().length() > 20) {
            throw new RuntimeException("用户名长度必须在 2 到 20 个字符之间");
        }
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        // 检查密码是否为空
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }
        // 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // 设置默认角色和状态
        if (user.getRole() == null) {
            user.setRole(User.Role.USER); // 默认角色
        }
        if (user.getStatus() == null) {
            user.setStatus(1); // 默认启用
        }
        // 保存用户
        return userRepository.save(user);
    }

    @Override
    public User login(String username, String password) {
        // 根据用户名查询用户
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }
        return user;
    }

    @Override
    public User findById(Long id) {
        Optional<User> optionalUser = userRepository.findById(id);
        return optionalUser.orElse(null);
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional
    public User update(User user) {
        // 查询原有用户
        User existingUser = findById(user.getId());
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        // 更新用户信息
        if (user.getUsername() != null && !user.getUsername().equals(existingUser.getUsername())) {
            // 检查用户名长度
            if (user.getUsername().length() < 2 || user.getUsername().length() > 20) {
                throw new RuntimeException("用户名长度必须在 2 到 20 个字符之间");
            }
            if (userRepository.existsByUsername(user.getUsername())) {
                throw new RuntimeException("用户名已存在");
            }
            existingUser.setUsername(user.getUsername());
        }
        if (user.getName() != null) {
            existingUser.setName(user.getName());
        }
        if (user.getPhone() != null) {
            existingUser.setPhone(user.getPhone());
        }
        if (user.getEmail() != null) {
            existingUser.setEmail(user.getEmail());
        }
        if (user.getRole() != null) {
            existingUser.setRole(user.getRole());
        }
        if (user.getStatus() != null) {
            existingUser.setStatus(user.getStatus());
        }
        
        return userRepository.save(existingUser);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    @Transactional
    public User updateStatus(Long id, Integer status) {
        User user = findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        return userRepository.save(user);
    }
}

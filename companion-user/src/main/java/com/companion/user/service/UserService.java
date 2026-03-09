package com.companion.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.companion.common.entity.User;

/**
 * 用户Service接口
 */
public interface UserService extends IService<User> {

    /**
     * 注册用户
     */
    User register(String username, String password, String nickname, Integer gender, Integer role);

    /**
     * 用户登录
     */
    User login(String username, String password);

    /**
     * 查询用户信息
     */
    User getUserInfo(Long userId);

    /**
     * 更新用户信息
     */
    boolean updateUserInfo(Long userId, User user);

    /**
     * 修改密码
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 根据用户名查询用户
     */
    User getUserByUsername(String username);

    /**
     * 根据手机号查询用户
     */
    User getUserByPhone(String phone);

    /**
     * 验证密码
     */
    boolean verifyPassword(String rawPassword, String encodedPassword);

    /**
     * 加密密码
     */
    String encodePassword(String password);
}

package com.companion.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.companion.common.constant.Constants;
import com.companion.common.entity.User;
import com.companion.common.exception.BizException;
import com.companion.user.mapper.UserMapper;
import com.companion.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户Service实现类
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public User register(String username, String password, String nickname, Integer gender, Integer role) {
        // 检查用户名是否已存在
        User existingUser = getUserByUsername(username);
        if (existingUser != null) {
            throw new BizException("用户名已存在");
        }

        // 检查性别与角色的合法性
        if (role.equals(Constants.Role.BUYER) && !gender.equals(Constants.Gender.FEMALE)) {
            throw new BizException("购买者只能是女性");
        }

        // 创建新用户
        User user = User.builder()
                .username(username)
                .password(encodePassword(password))
                .nickname(nickname)
                .gender(gender)
                .role(role)
                .status(Constants.UserStatus.ACTIVE)
                .balance(BigDecimal.ZERO)
                .depositAmount(BigDecimal.ZERO)
                .realNameStatus(0) // 未认证
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        boolean saved = save(user);
        if (!saved) {
            throw new BizException("用户注册失败");
        }

        log.info("User registered successfully: username={}, role={}", username, role);
        return user;
    }

    @Override
    public User login(String username, String password) {
        User user = getUserByUsername(username);
        if (user == null) {
            throw new BizException(401, "用户不存在");
        }

        if (!verifyPassword(password, user.getPassword())) {
            throw new BizException(401, "密码错误");
        }

        if (!Constants.UserStatus.ACTIVE.equals(user.getStatus())) {
            throw new BizException(403, "用户账户异常");
        }

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        updateById(user);

        log.info("User logged in successfully: username={}", username);
        return user;
    }

    @Override
    public User getUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return user;
    }

    @Override
    @Transactional
    public boolean updateUserInfo(Long userId, User userInfo) {
        User user = getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        // 更新允许修改的字段
        if (userInfo.getNickname() != null) {
            user.setNickname(userInfo.getNickname());
        }
        if (userInfo.getAvatarUrl() != null) {
            user.setAvatarUrl(userInfo.getAvatarUrl());
        }
        if (userInfo.getBio() != null) {
            user.setBio(userInfo.getBio());
        }
        if (userInfo.getAge() != null) {
            user.setAge(userInfo.getAge());
        }

        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    @Override
    @Transactional
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        if (!verifyPassword(oldPassword, user.getPassword())) {
            throw new BizException("原密码错误");
        }

        user.setPassword(encodePassword(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    @Override
    public User getUserByUsername(String username) {
        return baseMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
        );
    }

    @Override
    public User getUserByPhone(String phone) {
        return baseMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getPhone, phone)
        );
    }

    @Override
    public boolean verifyPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @Override
    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }
}

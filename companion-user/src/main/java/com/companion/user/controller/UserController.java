package com.companion.user.controller;

import com.companion.common.jwt.JwtUtil;
import com.companion.common.result.R;
import com.companion.user.dto.LoginRequest;
import com.companion.user.dto.RegisterRequest;
import com.companion.user.dto.UserResponse;
import com.companion.common.entity.User;
import com.companion.user.service.UserService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public R<UserResponse> register(@RequestBody @Validated RegisterRequest request) {
        log.info("Register request: username={}", request.getUsername());

        User user = userService.register(
                request.getUsername(),
                request.getPassword(),
                request.getNickname(),
                request.getGender(),
                request.getRole()
        );

        return R.success( "注册成功",convertToResponse(user));
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public R<LoginResponse> login(@RequestBody @Validated LoginRequest request) {
        log.info("Login request: username={}", request.getUsername());

        User user = userService.login(request.getUsername(), request.getPassword());

        // 生成JWT token，包含额外的用户信息
        java.util.Map<String, Object> claims = new java.util.HashMap<>();
        claims.put("phone", user.getPhone());
        claims.put("role", user.getRole());
        claims.put("gender", user.getGender());
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), claims);

        return R.success(

                "登录成功",
                                LoginResponse.builder()
                        .user(convertToResponse(user))
                        .token(token)
                        .build()
        );
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/{userId}")
    public R<UserResponse> getUserInfo(@PathVariable Long userId) {
        log.info("Get user info: userId={}", userId);

        User user = userService.getUserInfo(userId);
        return R.success(convertToResponse(user));
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/profile")
    public R<UserResponse> getProfile(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            return R.unauthorized("未授权");
        }

        String actualToken = token.substring(7);
        if (!jwtUtil.validateToken(actualToken)) {
            return R.unauthorized("token无效");
        }

        Long userId = jwtUtil.getUserId(actualToken);
        User user = userService.getUserInfo(userId);

        return R.success(convertToResponse(user));
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{userId}")
    public R<Void> updateUserInfo(
            @PathVariable Long userId,
            @RequestBody User userInfo) {
        log.info("Update user info: userId={}", userId);

        boolean success = userService.updateUserInfo(userId, userInfo);
        if (!success) {
            return R.fail("更新失败");
        }

        return R.success("更新成功");
    }

    /**
     * 修改密码
     */
    @PostMapping("/{userId}/change-password")
    public R<Void> changePassword(
            @PathVariable Long userId,
            @RequestBody ChangePasswordRequest request) {
        log.info("Change password: userId={}", userId);

        boolean success = userService.changePassword(
                userId,
                request.getOldPassword(),
                request.getNewPassword()
        );

        if (!success) {
            return R.fail("修改密码失败");
        }

        return R.success( "密码修改成功");
    }

    /**
     * 根据用户名查询用户
     */
    @GetMapping("/search/username/{username}")
    public R<UserResponse> getUserByUsername(@PathVariable String username) {
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return R.fail("用户不存在");
        }

        return R.success(convertToResponse(user));
    }

    /**
     * 将User实体转换为UserResponse
     */
    private UserResponse convertToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .phone(user.getPhone())
                .gender(user.getGender())
                .age(user.getAge())
                .role(user.getRole())
                .realNameStatus(user.getRealNameStatus())
                .bio(user.getBio())
                .status(user.getStatus())
                .depositAmount(user.getDepositAmount())
                .balance(user.getBalance())
                .createTime(user.getCreateTime())
                .build();
    }

    /**
     * 登录响应DTO
     */
    @lombok.Data
    @lombok.Builder
    public static class LoginResponse {
        private UserResponse user;
        private String token;
    }

    /**
     * 修改密码请求DTO
     */
    @lombok.Data
    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
    }
}

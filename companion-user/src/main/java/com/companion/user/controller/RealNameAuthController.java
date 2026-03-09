package com.companion.user.controller;

import com.companion.common.entity.RealNameAuth;
import com.companion.common.exception.BizException;
import com.companion.common.result.R;
import com.companion.common.util.UserContext;
import com.companion.user.dto.RealNameAuthRequest;
import com.companion.user.dto.RealNameAuthResponse;
import com.companion.user.dto.UploadIdCardResponse;
import com.companion.user.service.RealNameAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 实名认证Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class RealNameAuthController {

    private final RealNameAuthService realNameAuthService;

    /**
     * 上传身份证照片（正面、反面）
     * POST /api/user/upload-id-card
     */
    @PostMapping("/upload-id-card")
    public R<UploadIdCardResponse> uploadIdCard(
            @RequestParam("frontImage") MultipartFile frontImage,
            @RequestParam("backImage") MultipartFile backImage) {

        // 获取当前登录用户
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return R.unauthorized("请先登录");
        }

        log.info("Upload ID card images: userId={}", userId);

        try {
            realNameAuthService.uploadIdCardImages(frontImage, backImage, userId);

            // 返回上传成功的信息
            UploadIdCardResponse response = new UploadIdCardResponse();
            response.setSuccess(true);
            response.setMessage("身份证照片上传成功");

            return R.success(response);
        } catch (BizException e) {
            log.warn("Upload ID card failed: {}", e.getMessage());
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Upload ID card error: ", e);
            return R.error("上传失败: " + e.getMessage());
        }
    }

    /**
     * 人脸识别验证
     * POST /api/user/face-verify
     */
    @PostMapping("/face-verify")
    public R<FaceVerifyResponse> verifyFace(
            @RequestParam("faceImage") MultipartFile faceImage) {

        // 获取当前登录用户
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return R.unauthorized("请先登录");
        }

        log.info("Face verification: userId={}", userId);

        try {
            boolean verified = realNameAuthService.verifyFace(faceImage, userId);

            FaceVerifyResponse response = new FaceVerifyResponse();
            response.setVerified(verified);
            response.setMessage(verified ? "人脸识别成功" : "人脸识别失败");

            if (verified) {
                return R.success(response);
            } else {
                return R.fail("人脸识别失败，请重试");
            }
        } catch (BizException e) {
            log.warn("Face verification failed: {}", e.getMessage());
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Face verification error: ", e);
            return R.error("人脸识别出错: " + e.getMessage());
        }
    }

    /**
     * 提交实名认证
     * POST /api/user/submit-real-name
     */
    @PostMapping("/submit-real-name")
    public R<RealNameAuthResponse> submitRealNameAuth(
            @RequestBody RealNameAuthRequest request) {

        // 获取当前登录用户
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return R.unauthorized("请先登录");
        }

        log.info("Submit real name auth: userId={}", userId);

        try {
            // 验证请求参数
            if (request.getRealName() == null || request.getRealName().isEmpty()) {
                return R.fail("真实姓名不能为空");
            }
            if (request.getIdCard() == null || request.getIdCard().isEmpty()) {
                return R.fail("身份证号不能为空");
            }
            if (request.getFrontImageUrl() == null || request.getFrontImageUrl().isEmpty()) {
                return R.fail("身份证正面照片URL不能为空");
            }
            if (request.getBackImageUrl() == null || request.getBackImageUrl().isEmpty()) {
                return R.fail("身份证反面照片URL不能为空");
            }

            // 提交实名认证
            RealNameAuth auth = realNameAuthService.submitRealNameAuth(
                    userId,
                    request.getRealName(),
                    request.getIdCard(),
                    request.getFrontImageUrl(),
                    request.getBackImageUrl()
            );

            // 构建响应
            RealNameAuthResponse response = RealNameAuthResponse.builder()
                    .id(auth.getId())
                    .userId(auth.getUserId())
                    .realName(auth.getRealName())
                    .idCard(auth.getIdCard()) // 已脱敏
                    .authStatus(auth.getAuthStatus())
                    .authStatusDesc("待审核")
                    .createTime(auth.getCreateTime())
                    .build();

            return R.success(response, "实名认证已提交，请等待审核");
        } catch (BizException e) {
            log.warn("Submit real name auth failed: {}", e.getMessage());
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Submit real name auth error: ", e);
            return R.error("提交失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户的实名认证记录
     * GET /api/user/real-name-auth
     */
    @GetMapping("/real-name-auth")
    public R<RealNameAuthResponse> getRealNameAuth() {

        // 获取当前登录用户
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return R.unauthorized("请先登录");
        }

        try {
            RealNameAuth auth = realNameAuthService.getUserAuthRecord(userId);

            if (auth == null) {
                return R.fail("未找到实名认证记录");
            }

            // 构建状态描述
            String statusDesc = getAuthStatusDesc(auth.getAuthStatus());

            RealNameAuthResponse response = RealNameAuthResponse.builder()
                    .id(auth.getId())
                    .userId(auth.getUserId())
                    .realName(auth.getRealName())
                    .idCard(auth.getIdCard()) // 已脱敏
                    .faceImageUrl(auth.getFaceImageUrl())
                    .authStatus(auth.getAuthStatus())
                    .authStatusDesc(statusDesc)
                    .rejectReason(auth.getRejectReason())
                    .createTime(auth.getCreateTime())
                    .build();

            return R.success(response);
        } catch (Exception e) {
            log.error("Get real name auth error: ", e);
            return R.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 管理员审核实名认证（后期实现）
     * PUT /api/user/audit-real-name/{id}?status=1&remark=xxx
     */
    @PutMapping("/audit-real-name/{id}")
    public R<Void> auditRealNameAuth(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String remark) {

        // 这里应该检查当前用户是否为管理员
        UserContext.UserInfo userInfo = UserContext.getUser();
        if (userInfo == null) {
            return R.unauthorized("请先登录");
        }

        // TODO: 添加管理员权限检查
        // if (!isAdmin(userInfo.getRole())) {
        //     return R.forbidden("只有管理员可以审核实名认证");
        // }

        log.info("Audit real name auth: authId={}, status={}, auditor={}", id, status, userInfo.getUserId());

        try {
            boolean success = realNameAuthService.auditRealNameAuth(id, status, remark);

            if (success) {
                String message = status == 1 ? "实名认证已通过" : "实名认证已驳回";
                return R.success(null, message);
            } else {
                return R.fail("审核失败");
            }
        } catch (BizException e) {
            log.warn("Audit real name auth failed: {}", e.getMessage());
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Audit real name auth error: ", e);
            return R.error("审核出错: " + e.getMessage());
        }
    }

    /**
     * 获取认证状态描述
     */
    private String getAuthStatusDesc(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "待审核";
            case 1 -> "已认证";
            case 2 -> "已驳回";
            default -> "未知";
        };
    }

    /**
     * 人脸验证响应DTO
     */
    @lombok.Data
    public static class FaceVerifyResponse {
        private Boolean verified;
        private String message;
    }
}

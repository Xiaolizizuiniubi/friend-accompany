package com.companion.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.companion.common.entity.RealNameAuth;
import com.companion.common.entity.User;
import com.companion.common.exception.BizException;
import com.companion.common.util.FileUploadUtil;
import com.companion.common.util.IdCardMaskUtil;
import com.companion.common.util.UserContext;
import com.companion.user.mapper.RealNameAuthMapper;
import com.companion.user.service.RealNameAuthService;
import com.companion.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * 实名认证Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RealNameAuthServiceImpl extends ServiceImpl<RealNameAuthMapper, RealNameAuth> implements RealNameAuthService {

    private final RealNameAuthMapper realNameAuthMapper;
    private final UserService userService;
    private final FileUploadUtil fileUploadUtil;

    @Override
    @Transactional
    public void uploadIdCardImages(MultipartFile frontImage, MultipartFile backImage, Long userId) {
        if (frontImage == null || frontImage.isEmpty()) {
            throw new BizException("正面照片不能为空");
        }
        if (backImage == null || backImage.isEmpty()) {
            throw new BizException("反面照片不能为空");
        }

        // 验证用户存在
        User user = userService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        try {
            // 上传身份证照片
            FileUploadUtil.IdCardImageResult result = fileUploadUtil.uploadIdCardImages(frontImage, backImage);
            log.info("ID card images uploaded successfully: userId={}, front={}, back={}",
                    userId, result.getFrontImageUrl(), result.getBackImageUrl());
        } catch (Exception e) {
            log.error("Failed to upload ID card images: userId={}", userId, e);
            throw new BizException("上传身份证照片失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean verifyFace(MultipartFile faceImage, Long userId) {
        if (faceImage == null || faceImage.isEmpty()) {
            throw new BizException("人脸照片不能为空");
        }

        // 验证用户存在
        User user = userService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        try {
            // 上传人脸照片
            String faceImageUrl = fileUploadUtil.uploadFaceImage(faceImage);

            // 模拟人脸识别验证（实际应集成第三方API）
            // 这里简单地返回true，表示验证成功
            boolean verified = simulateFaceVerification(faceImageUrl);

            if (verified) {
                log.info("Face verification successful: userId={}", userId);
            } else {
                log.warn("Face verification failed: userId={}", userId);
            }

            return verified;
        } catch (Exception e) {
            log.error("Failed to verify face: userId={}", userId, e);
            throw new BizException("人脸验证失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public RealNameAuth submitRealNameAuth(Long userId, String realName, String idCard,
                                          String frontImageUrl, String backImageUrl) {
        // 验证参数
        if (realName == null || realName.isEmpty()) {
            throw new BizException("真实姓名不能为空");
        }
        if (idCard == null || !IdCardMaskUtil.isValidIdCard(idCard)) {
            throw new BizException("身份证号格式不正确，应为18位数字");
        }
        if (frontImageUrl == null || frontImageUrl.isEmpty()) {
            throw new BizException("身份证正面照片URL不能为空");
        }
        if (backImageUrl == null || backImageUrl.isEmpty()) {
            throw new BizException("身份证反面照片URL不能为空");
        }

        // 验证用户存在
        User user = userService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        // 检查用户是否已有待审核或已通过的认证记录
        RealNameAuth existingAuth = realNameAuthMapper.selectByUserId(userId);
        if (existingAuth != null && (existingAuth.getAuthStatus() == 0 || existingAuth.getAuthStatus() == 1)) {
            throw new BizException("您已提交过实名认证，无需重复提交");
        }

        // 创建新的实名认证记录
        RealNameAuth realNameAuth = RealNameAuth.builder()
                .userId(userId)
                .realName(realName)
                // 身份证号脱敏存储只保留前4后4
                .idCard(IdCardMaskUtil.maskIdCard(idCard))
                .frontImageUrl(frontImageUrl)
                .backImageUrl(backImageUrl)
                .authStatus(0) // 待审核
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        boolean saved = save(realNameAuth);
        if (!saved) {
            throw new BizException("提交实名认证失败");
        }

        log.info("Real name auth submitted: userId={}, id={}", userId, realNameAuth.getId());
        return realNameAuth;
    }

    @Override
    public RealNameAuth getUserAuthRecord(Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        return realNameAuthMapper.selectByUserId(userId);
    }

    @Override
    @Transactional
    public boolean auditRealNameAuth(Long authId, Integer status, String remark) {
        if (status == null || (status != 1 && status != 2)) {
            throw new BizException("审核状态无效（1-通过,2-驳回）");
        }

        RealNameAuth auth = getById(authId);
        if (auth == null) {
            throw new BizException("实名认证记录不存在");
        }

        // 如果已审核过，禁止重复审核
        if (auth.getAuthStatus() != 0) {
            throw new BizException("该认证记录已审核，不能再次审核");
        }

        // 更新认证状态
        auth.setAuthStatus(status);
        if (status == 1) {
            // 通过：更新auth_time
            auth.setAuthTime(LocalDateTime.now());
        } else {
            // 驳回：保存驳回原因
            auth.setRejectReason(remark);
        }
        auth.setUpdateTime(LocalDateTime.now());

        boolean updated = updateById(auth);

        // 如果通过审核，更新user表的real_name_status
        if (status == 1 && updated) {
            User user = userService.getById(auth.getUserId());
            if (user != null) {
                user.setRealNameStatus(1); // 已认证
                userService.updateById(user);
                log.info("User real name status updated: userId={}", auth.getUserId());
            }
        }

        if (updated) {
            log.info("Real name auth audited: authId={}, status={}", authId, status);
        }

        return updated;
    }

    @Override
    public boolean isUserRealNameVerified(Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return false;
        }
        return user.getRealNameStatus() != null && user.getRealNameStatus() == 1;
    }

    /**
     * 模拟人脸识别验证
     * 实际应集成第三方人脸识别API（如云从、云智慧等）
     *
     * @param faceImageUrl 人脸照片URL
     * @return 验证结果
     */
    private boolean simulateFaceVerification(String faceImageUrl) {
        // 这里模拟人脸识别，实际应调用第三方API
        // 如：阿里云人脸识别、腾讯云人脸识别等

        // 简单的模拟：如果URL不为空则认为验证成功
        if (faceImageUrl == null || faceImageUrl.isEmpty()) {
            return false;
        }

        // 实际实现中应该调用第三方API
        // 例如：
        // FaceRecognitionResult result = faceRecognitionClient.verify(faceImageUrl);
        // return result.isMatched();

        log.debug("Simulate face verification: {}", faceImageUrl);
        return true;
    }
}

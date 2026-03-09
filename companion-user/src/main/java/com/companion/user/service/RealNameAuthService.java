package com.companion.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.companion.common.entity.RealNameAuth;
import org.springframework.web.multipart.MultipartFile;

/**
 * 实名认证Service接口
 */
public interface RealNameAuthService extends IService<RealNameAuth> {

    /**
     * 上传身份证照片
     */
    void uploadIdCardImages(MultipartFile frontImage, MultipartFile backImage, Long userId);

    /**
     * 上传人脸照片进行人脸识别
     */
    boolean verifyFace(MultipartFile faceImage, Long userId);

    /**
     * 提交实名认证
     */
    RealNameAuth submitRealNameAuth(Long userId, String realName, String idCard, String frontImageUrl, String backImageUrl);

    /**
     * 获取用户的实名认证记录
     */
    RealNameAuth getUserAuthRecord(Long userId);

    /**
     * 管理员审核实名认证
     */
    boolean auditRealNameAuth(Long authId, Integer status, String remark);

    /**
     * 检查用户是否已通过实名认证
     */
    boolean isUserRealNameVerified(Long userId);
}

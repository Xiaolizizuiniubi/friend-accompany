package com.companion.user.controller;

import com.companion.common.constant.AgreementTypeConstants;
import com.companion.common.entity.AgreementSign;
import com.companion.common.exception.BizException;
import com.companion.common.result.R;
import com.companion.common.util.UserContext;
import com.companion.user.dto.AgreementContentResponse;
import com.companion.user.dto.AgreementSignRequest;
import com.companion.user.dto.AgreementSignResponse;
import com.companion.user.service.AgreementSignService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 协议签署Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class AgreementSignController {

    private final AgreementSignService agreementSignService;

    /**
     * 获取协议内容
     * GET /api/user/agreement/{type}
     */
    @GetMapping("/agreement/{type}")
    public R<AgreementContentResponse> getAgreementContent(
            @PathVariable Integer type) {

        log.info("Get agreement content: type={}", type);

        try {
            // 验证协议类型有效
            if (!agreementSignService.isValidAgreementType(type)) {
                return R.fail("无效的协议类型");
            }

            // 获取协议内容
            String content = agreementSignService.getAgreementContent(type);

            // 检查当前用户是否已签署（可选，用户未登录时返回false）
            Long userId = UserContext.getUserId();
            boolean signed = userId != null && agreementSignService.hasUserSigned(userId, type);

            AgreementContentResponse response = AgreementContentResponse.builder()
                    .agreementType(type)
                    .agreementTypeName(getAgreementTypeName(type))
                    .content(content)
                    .signed(signed)
                    .build();

            return R.success(response);
        } catch (BizException e) {
            log.warn("Get agreement content failed: {}", e.getMessage());
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Get agreement content error: ", e);
            return R.error("获取协议内容失败: " + e.getMessage());
        }
    }

    /**
     * 签署协议
     * POST /api/user/sign-agreement
     */
    @PostMapping("/sign-agreement")
    public R<AgreementSignResponse> signAgreement(
            @RequestBody @Valid AgreementSignRequest request,
            HttpServletRequest httpRequest) {

        // 获取当前登录用户
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return R.unauthorized("请先登录");
        }

        log.info("Sign agreement: userId={}, type={}", userId, request.getAgreementType());

        try {
            // 验证协议类型有效
            if (!agreementSignService.isValidAgreementType(request.getAgreementType())) {
                return R.fail("无效的协议类型");
            }

            // 获取IP地址
            String ipAddress = getClientIp(httpRequest);

            // 获取User-Agent
            String userAgent = httpRequest.getHeader("User-Agent");

            // 签署协议
            AgreementSign agreementSign = agreementSignService.signAgreement(
                    userId,
                    request.getAgreementType(),
                    ipAddress,
                    userAgent
            );

            AgreementSignResponse response = AgreementSignResponse.builder()
                    .id(agreementSign.getId())
                    .userId(agreementSign.getUserId())
                    .agreementType(agreementSign.getAgreementType())
                    .agreementTypeName(getAgreementTypeName(agreementSign.getAgreementType()))
                    .signTime(agreementSign.getSignTime())
                    .ipAddress(agreementSign.getIpAddress())
                    .createTime(agreementSign.getCreateTime())
                    .success(true)
                    .message("协议签署成功")
                    .build();

            return R.success( "协议签署成功",response);
        } catch (BizException e) {
            log.warn("Sign agreement failed: {}", e.getMessage());
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("Sign agreement error: ", e);
            return R.error("协议签署失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户已签署的所有协议
     * GET /api/user/agreements
     */
    @GetMapping("/agreements")
    public R<GetUserAgreementsResponse> getUserAgreements() {

        // 获取当前登录用户
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return R.unauthorized("请先登录");
        }

        try {
            var agreements = agreementSignService.getUserSignedAgreements(userId);

            GetUserAgreementsResponse response = new GetUserAgreementsResponse();
            response.setTotal(agreements.size());
            response.setAgreements(agreements.stream()
                    .map(sign -> AgreementSignResponse.builder()
                            .id(sign.getId())
                            .userId(sign.getUserId())
                            .agreementType(sign.getAgreementType())
                            .agreementTypeName(getAgreementTypeName(sign.getAgreementType()))
                            .signTime(sign.getSignTime())
                            .ipAddress(sign.getIpAddress())
                            .createTime(sign.getCreateTime())
                            .build())
                    .toList());

            return R.success(response);
        } catch (Exception e) {
            log.error("Get user agreements error: ", e);
            return R.error("获取已签署协议失败: " + e.getMessage());
        }
    }

    /**
     * 检查用户是否已签署某个协议
     * GET /api/user/agreement/check/{type}
     */
    @GetMapping("/agreement/check/{type}")
    public R<CheckAgreementResponse> checkAgreement(@PathVariable Integer type) {

        // 获取当前登录用户
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return R.unauthorized("请先登录");
        }

        try {
            boolean signed = agreementSignService.hasUserSigned(userId, type);

            CheckAgreementResponse response = new CheckAgreementResponse();
            response.setAgreementType(type);
            response.setAgreementTypeName(getAgreementTypeName(type));
            response.setSigned(signed);

            return R.success(response);
        } catch (Exception e) {
            log.error("Check agreement error: ", e);
            return R.error("检查协议签署状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        // 首先检查X-Forwarded-For头（用于代理或负载均衡环境）
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // X-Forwarded-For格式: ip1, ip2, ip3...
            return xForwardedFor.split(",")[0].trim();
        }

        // 检查X-Real-IP头
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        // 直接获取请求者IP
        String ip = request.getRemoteAddr();
        return ip != null ? ip : "unknown";
    }

    /**
     * 获取协议类型名称
     */
    private String getAgreementTypeName(Integer type) {
        if (type == null) {
            return "未知";
        }
        return switch (type) {
            case 1 -> "陪玩服务协议";
            case 2 -> "押金托管规则";
            case 3 -> "隐私政策";
            default -> "未知";
        };
    }

    /**
     * 获取用户协议列表响应
     */
    @lombok.Data
    public static class GetUserAgreementsResponse {
        private Integer total;
        private java.util.List<AgreementSignResponse> agreements;
    }

    /**
     * 检查协议签署状态响应
     */
    @lombok.Data
    public static class CheckAgreementResponse {
        private Integer agreementType;
        private String agreementTypeName;
        private Boolean signed;
    }
}

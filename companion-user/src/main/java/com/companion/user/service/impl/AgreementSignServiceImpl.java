package com.companion.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.companion.common.constant.AgreementTypeConstants;
import com.companion.common.entity.AgreementSign;
import com.companion.common.entity.User;
import com.companion.common.exception.BizException;
import com.companion.user.mapper.AgreementSignMapper;
import com.companion.user.service.AgreementSignService;
import com.companion.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 协议签署Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgreementSignServiceImpl extends ServiceImpl<AgreementSignMapper, AgreementSign> implements AgreementSignService {

    private final AgreementSignMapper agreementSignMapper;
    private final UserService userService;

    @Override
    @Transactional
    public AgreementSign signAgreement(Long userId, Integer agreementType, String ipAddress, String userAgent) {
        // 验证用户存在
        User user = userService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        // 验证协议类型有效
        if (!isValidAgreementType(agreementType)) {
            throw new BizException("无效的协议类型");
        }

        // 创建签署记录
        AgreementSign agreementSign = AgreementSign.builder()
                .userId(userId)
                .agreementType(agreementType)
                .signTime(LocalDateTime.now())
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .createTime(LocalDateTime.now())
                .build();

        boolean saved = save(agreementSign);
        if (!saved) {
            throw new BizException("协议签署失败");
        }

        log.info("Agreement signed: userId={}, type={}, ip={}", userId, agreementType, ipAddress);
        return agreementSign;
    }

    @Override
    public List<AgreementSign> getUserSignedAgreements(Long userId) {
        return agreementSignMapper.selectByUserId(userId);
    }

    @Override
    public boolean hasUserSigned(Long userId, Integer agreementType) {
        AgreementSign sign = agreementSignMapper.selectByUserIdAndType(userId, agreementType);
        return sign != null;
    }

    @Override
    public String getAgreementContent(Integer agreementType) {
        if (!isValidAgreementType(agreementType)) {
            throw new BizException("无效的协议类型");
        }

        return switch (agreementType) {
            case 1 -> SERVICE_AGREEMENT_CONTENT;
            case 2 -> DEPOSIT_RULES_CONTENT;
            case 3 -> PRIVACY_POLICY_CONTENT;
            default -> "协议内容未找到";
        };
    }

    @Override
    public boolean isValidAgreementType(Integer agreementType) {
        if (agreementType == null) {
            return false;
        }
        return agreementType.equals(AgreementTypeConstants.SERVICE_AGREEMENT) ||
                agreementType.equals(AgreementTypeConstants.DEPOSIT_RULES) ||
                agreementType.equals(AgreementTypeConstants.PRIVACY_POLICY);
    }

    /**
     * 陪玩服务协议内容
     */
    private static final String SERVICE_AGREEMENT_CONTENT = """
            <h1>陪玩服务协议</h1>
            <p>最后修改日期：2026年3月9日</p>

            <h2>第一条 服务定义</h2>
            <p>本平台为购买者（女性用户）和陪玩服务提供者提供线下陪伴服务的撮合会员平台。购买者可通过本平台寻找合适的陪玩服务提供者，陪玩服务提供者可通过本平台提供陪唱、陪游、游戏陪玩等服务。</p>

            <h2>第二条 用户责任</h2>
            <p>1. 购买者应当真实、准确地提供个人信息，承担由虚假信息带来的所有后果。</p>
            <p>2. 购买者应当尊重陪玩服务提供者的人格和隐私，不进行性骚扰、人身攻击等不当行为。</p>
            <p>3. 陪玩服务提供者应当按照约定提供优质服务，不进行欺诈、强制消费等违法行为。</p>

            <h2>第三条 服务规范</h2>
            <p>1. 服务应在安全、公开的场所进行，禁止在私人住宅、酒店房间等场所服务。</p>
            <p>2. 任何人不得利用本平台进行违法犯罪活动，包括但不限于：</p>
            <ul>
                <li>人身伤害</li>
                <li>性骚扰或性暴力</li>
                <li>诈骗或敲诈</li>
                <li>毒品交易</li>
            </ul>

            <h2>第四条 责任免除</h2>
            <p>因用户违反本协议或法律规定造成的损害，本平台不承担责任。</p>

            <h2>第五条 争议解决</h2>
            <p>本协议的解释和争议解决适用中华人民共和国法律。</p>

            <p>我已阅读并同意以上条款。</p>
            """;

    /**
     * 押金托管规则内容
     */
    private static final String DEPOSIT_RULES_CONTENT = """
            <h1>押金托管规则</h1>
            <p>最后修改日期：2026年3月9日</p>

            <h2>第一条 押金政策</h2>
            <p>1. 陪玩服务提供者必须缴纳平台押金，最低金额为500元。</p>
            <p>2. 押金用于保证服务提供者的服务质量和合规性。</p>

            <h2>第二条 押金扣除</h2>
            <p>出现以下情况，平台有权全部或部分扣除押金：</p>
            <ul>
                <li>违反服务规范，被用户投诉</li>
                <li>欺诈或提供虚假信息</li>
                <li>严重违反平台规则</li>
                <li>被司法机关调查或处罚</li>
            </ul>

            <h2>第三条 押金退退</h2>
            <p>1. 提供者注销账户时，平台应在30个工作日内退还押金。</p>
            <p>2. 退还押金不代表原提供者免除已产生的责任。</p>

            <h2>第四条 异议处理</h2>
            <p>对押金扣除有异议的，应在7日内向平台提出申诉。平台将在14日内处理。</p>

            <p>我已阅读并同意以上条款。</p>
            """;

    /**
     * 隐私政策内容
     */
    private static final String PRIVACY_POLICY_CONTENT = """
            <h1>隐私政策</h1>
            <p>最后修改日期：2026年3月9日</p>

            <h2>第一条 信息收集</h2>
            <p>我们收集以下个人信息：</p>
            <ul>
                <li>注册信息：姓名、电话、身份证号、性别、出生日期</li>
                <li>认证信息：身份证照片、人脸照片</li>
                <li>交易信息：订单详情、支付记录</li>
                <li>技术信息：IP地址、设备信息、浏览历史</li>
            </ul>

            <h2>第二条 信息使用</h2>
            <p>我们仅将您的个人信息用于：</p>
            <ul>
                <li>提供和改进本服务</li>
                <li>身份验证和安全</li>
                <li>客户服务和支持</li>
                <li>法律合规</li>
            </ul>

            <h2>第三条 信息保护</h2>
            <p>1. 我们采取行业标准的安全措施保护您的个人信息。</p>
            <p>2. 我们不会向第三方出售或租用您的个人信息。</p>
            <p>3. 法律或监管要求情况下除外。</p>

            <h2>第四条 用户权利</h2>
            <p>您有权：</p>
            <ul>
                <li>访问您的个人信息</li>
                <li>更正或删除您的个人信息</li>
                <li>拒绝接收营销信息</li>
            </ul>

            <h2>第五条 联系我们</h2>
            <p>如有隐私相关问题，请发邮件至：privacy@companionapp.com</p>

            <p>我已阅读并同意以上条款。</p>
            """;
}

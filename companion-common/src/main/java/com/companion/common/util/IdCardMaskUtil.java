package com.companion.common.util;

/**
 * 身份证号脱敏工具类
 */
public class IdCardMaskUtil {

    /**
     * 脱敏身份证号（仅显示前4后4）
     * 例如：110101199003071234 -> 1101****1234
     *
     * @param idCard 身份证号
     * @return 脱敏后的身份证号
     */
    public static String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) {
            return idCard;
        }

        String prefix = idCard.substring(0, 4);
        String suffix = idCard.substring(idCard.length() - 4);
        return prefix + "****" + suffix;
    }

    /**
     * 验证身份证号格式
     *
     * @param idCard 身份证号
     * @return 是否有效
     */
    public static boolean isValidIdCard(String idCard) {
        if (idCard == null || idCard.isEmpty()) {
            return false;
        }

        // 简单的格式验证（18位数字）
        return idCard.matches("^\\d{18}$");
    }

    /**
     * 检查两个身份证号是否匹配（用于验证）
     *
     * @param idCard1 身份证号1
     * @param idCard2 身份证号2
     * @return 是否匹配
     */
    public static boolean matches(String idCard1, String idCard2) {
        if (idCard1 == null || idCard2 == null) {
            return false;
        }
        return idCard1.equals(idCard2);
    }
}

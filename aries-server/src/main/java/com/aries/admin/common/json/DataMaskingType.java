package com.aries.admin.common.json;

/**
 * 数据脱敏类型（规范 10.2）：与 {@link DataMasking} 注解配合使用，仅在 API 响应 JSON 输出时脱敏，
 * 不污染数据库读写路径。脱敏标记为连续星号（** 及以上），已脱敏值重复脱敏时原样输出保持幂等。
 */
public enum DataMaskingType {

    /** 手机号：138****5678 */
    PHONE,

    /** 中文姓名：张** */
    CHINESE_NAME,

    /** 身份证号：前 6 位 + ******** + 后 4 位 */
    ID_CARD,

    /** 邮箱：a***@qq.com */
    EMAIL,

    /** 银行卡号：仅保留后 4 位 */
    BANK_CARD,

    /** 地址：保留前 6 位 */
    ADDRESS;

    /**
     * 按类型脱敏；已含脱敏标记的值原样返回（幂等）
     */
    public String mask(String value) {
        if (isMasked(value)) {
            return value;
        }
        int len = value.length();
        return switch (this) {
            case PHONE -> isPlainMobile(value)
                    ? value.substring(0, 3) + "****" + value.substring(7)
                    : value;
            case CHINESE_NAME -> len <= 1 ? value : value.substring(0, 1) + "**";
            case ID_CARD -> len >= 12
                    ? value.substring(0, 6) + "********" + value.substring(len - 4)
                    : value;
            case EMAIL -> {
                int at = value.indexOf('@');
                yield at < 1 ? value : value.charAt(0) + "***" + value.substring(at);
            }
            case BANK_CARD -> len >= 8 ? "************" + value.substring(len - 4) : value;
            case ADDRESS -> len <= 6 ? value : value.substring(0, 6) + "******";
        };
    }

    /**
     * 是否为纯数字 11 位手机号
     */
    private boolean isPlainMobile(String value) {
        if (value.length() != 11) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 是否已含脱敏标记（连续 2 个及以上星号）——姓名/手机/邮箱/证件等真实值不会包含星号
     */
    public static boolean isMasked(String value) {
        if (value == null) {
            return true;
        }
        int run = 0;
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) == '*') {
                run++;
                if (run >= 2) {
                    return true;
                }
            } else {
                run = 0;
            }
        }
        return false;
    }
}

package com.qingcheng.campusmarket.util;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.HanyuPinyinVCharType;

/**
 * 为商品生成拼音检索串。标题中的汉字会同时写入全拼和首字母，
 * 例如“计算机二级教材”会补充“jisuanjierjijiaocai jsjejjc”。
 */
public final class PinyinUtil {

    private static final HanyuPinyinOutputFormat FORMAT = new HanyuPinyinOutputFormat();

    static {
        FORMAT.setCaseType(HanyuPinyinCaseType.LOWERCASE);
        FORMAT.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
        FORMAT.setVCharType(HanyuPinyinVCharType.WITH_V);
    }

    private PinyinUtil() {
    }

    public static String buildSearchText(String title) {
        if (title == null || title.trim().isEmpty()) {
            return "";
        }
        StringBuilder full = new StringBuilder();
        StringBuilder initials = new StringBuilder();
        for (char ch : title.toCharArray()) {
            if (ch > 127) {
                String[] arr = null;
                try {
                    arr = PinyinHelper.toHanyuPinyinStringArray(ch, FORMAT);
                } catch (Exception ignored) {
                    // 生僻字或非汉字保持原文，不影响其他字符的转换
                }
                if (arr != null && arr.length > 0) {
                    String py = arr[0];
                    full.append(py);
                    initials.append(py.charAt(0));
                } else {
                    full.append(ch);
                }
            } else if (Character.isLetterOrDigit(ch)) {
                full.append(Character.toLowerCase(ch));
            } else if (ch == ' ') {
                full.append(' ');
            }
        }
        return full + " " + initials;
    }
}

package com.qingcheng.campusmarket;

import com.qingcheng.campusmarket.common.LoginUser;
import com.qingcheng.campusmarket.util.JwtUtil;
import com.qingcheng.campusmarket.util.OrderNoUtil;
import com.qingcheng.campusmarket.util.PinyinUtil;
import com.qingcheng.campusmarket.util.SearchUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoreUtilsTest {

    private static final String SECRET = "qingcheng-campus-market-unit-test-secret-2026";

    @Test
    void jwtShouldRoundTripUser() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 1);
        String token = jwtUtil.createToken(8L, "林小满", "USER");
        LoginUser user = jwtUtil.parseToken(token);
        assertEquals(8L, user.getId());
        assertEquals("林小满", user.getNickname());
        assertEquals("USER", user.getRole());
    }

    @Test
    void pinyinShouldContainFullSpellingAndInitials() {
        String text = PinyinUtil.buildSearchText("计算机组成原理 第5版");
        assertNotNull(text);
        assertTrue(text.contains("jisuanjizuchengyuanli"));
        assertTrue(text.contains("jsjzcyl"));
        assertTrue(text.contains("5"));
    }

    @Test
    void booleanKeywordShouldStripSyntaxCharacters() {
        assertEquals("+高数 +教材", SearchUtil.booleanKeyword(" 高数 + 教材 "));
    }

    @Test
    void orderNumberShouldHaveExpectedPrefix() {
        String orderNo = OrderNoUtil.next();
        assertTrue(orderNo.startsWith("QH"));
        assertEquals(20, orderNo.length());
    }
}

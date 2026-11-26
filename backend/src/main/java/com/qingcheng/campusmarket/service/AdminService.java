package com.qingcheng.campusmarket.service;

import com.qingcheng.campusmarket.common.BizException;
import com.qingcheng.campusmarket.common.PageResult;
import com.qingcheng.campusmarket.dto.AdminStatsVO;
import com.qingcheng.campusmarket.dto.DailyStat;
import com.qingcheng.campusmarket.dto.OrderVO;
import com.qingcheng.campusmarket.dto.ProductQuery;
import com.qingcheng.campusmarket.entity.SystemConfig;
import com.qingcheng.campusmarket.entity.User;
import com.qingcheng.campusmarket.mapper.AdminMapper;
import com.qingcheng.campusmarket.mapper.ConfigMapper;
import com.qingcheng.campusmarket.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminMapper adminMapper;
    private final UserMapper userMapper;
    private final ConfigMapper configMapper;

    public AdminStatsVO stats() {
        AdminStatsVO vo = new AdminStatsVO();
        vo.setUserCount(adminMapper.countUsers());
        vo.setProductCount(adminMapper.countProducts());
        vo.setOnSaleCount(adminMapper.countOnSale());
        vo.setOrderCount(adminMapper.countOrders());
        vo.setTodayOrderCount(adminMapper.countTodayOrders());
        vo.setPendingOrderCount(adminMapper.countPendingOrders());
        vo.setMessageCount(adminMapper.countMessages());
        vo.setTotalAmount(adminMapper.sumCompletedAmount());
        vo.setTodayAmount(adminMapper.sumTodayAmount());
        vo.setCategoryStats(adminMapper.categoryStats());
        List<DailyStat> raw = adminMapper.dailyStats(6);
        Map<String, DailyStat> map = new HashMap<>();
        for (DailyStat item : raw) {
            map.put(item.getDate(), item);
        }
        List<DailyStat> result = new ArrayList<>();
        DateTimeFormatter keyFormat = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 6; i >= 0; i--) {
            String key = LocalDate.now().minusDays(i).format(keyFormat);
            DailyStat item = map.get(key);
            if (item == null) {
                item = new DailyStat();
                item.setDate(key);
                item.setOrderCount(0L);
                item.setAmount(java.math.BigDecimal.ZERO);
            }
            result.add(item);
        }
        vo.setDailyStats(result);
        return vo;
    }

    public PageResult<User> users(String keyword, Integer status, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 50);
        int offset = (safePage - 1) * safeSize;
        String kw = keyword == null ? null : keyword.trim();
        return PageResult.of(userMapper.page(kw, status, offset, safeSize),
                userMapper.countPage(kw, status), safePage, safeSize);
    }

    public PageResult<OrderVO> orders(String keyword, String status, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 50);
        int offset = (safePage - 1) * safeSize;
        String kw = keyword == null ? null : keyword.trim();
        return PageResult.of(adminMapper.listOrders(kw, status, offset, safeSize),
                adminMapper.countOrdersForAdmin(kw, status), safePage, safeSize);
    }

    @Transactional
    public void changeUserStatus(Long operatorId, Long userId, Integer status) {
        if (operatorId.equals(userId)) {
            throw new BizException("不能停用当前登录的管理员账号");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        if ("ADMIN".equals(user.getRole())) {
            throw new BizException("不能停用管理员账号");
        }
        userMapper.updateStatus(userId, status == null ? 0 : status);
    }

    @Transactional
    public void verifyStudent(Long userId, Integer verified) {
        if (userMapper.findById(userId) == null) {
            throw new BizException(404, "用户不存在");
        }
        userMapper.updateVerified(userId, verified == null ? 0 : verified);
    }

    public List<SystemConfig> configs() {
        return configMapper.listAll();
    }

    @Transactional
    public void updateConfigs(Map<String, String> values) {
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (configMapper.findByKey(entry.getKey()) == null) {
                continue;
            }
            configMapper.updateValue(entry.getKey(), entry.getValue());
        }
    }
}

package com.qingcheng.campusmarket.service;

import com.qingcheng.campusmarket.common.BizException;
import com.qingcheng.campusmarket.dto.LoginRequest;
import com.qingcheng.campusmarket.dto.LoginResponse;
import com.qingcheng.campusmarket.dto.RegisterRequest;
import com.qingcheng.campusmarket.entity.User;
import com.qingcheng.campusmarket.mapper.UserMapper;
import com.qingcheng.campusmarket.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        String username = request.getUsername().trim();
        if (userMapper.countByUsername(username) > 0) {
            throw new BizException("该用户名已被注册");
        }
        if (StringUtils.hasText(request.getStudentNo())
                && userMapper.countByStudentNo(request.getStudentNo().trim()) > 0) {
            throw new BizException("该学号已绑定其他账号");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname().trim());
        user.setStudentNo(trim(request.getStudentNo()));
        user.setSchool(trim(request.getSchool()));
        user.setCollege(trim(request.getCollege()));
        user.setPhone(trim(request.getPhone()));
        user.setEmail(trim(request.getEmail()));
        user.setStudentVerified(0);
        user.setCreditScore(100);
        user.setRole("USER");
        user.setStatus(1);
        user.setAvatar("/uploads/demo/avatar-default.png");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        String token = jwtUtil.createToken(user.getId(), user.getNickname(), user.getRole());
        return new LoginResponse(token, user);
    }

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername().trim());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码不正确");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException("账号已被停用，请联系平台管理员");
        }
        String token = jwtUtil.createToken(user.getId(), user.getNickname(), user.getRole());
        return new LoginResponse(token, user);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}

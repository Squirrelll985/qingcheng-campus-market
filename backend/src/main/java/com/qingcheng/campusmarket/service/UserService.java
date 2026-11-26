package com.qingcheng.campusmarket.service;

import com.qingcheng.campusmarket.common.BizException;
import com.qingcheng.campusmarket.dto.PasswordRequest;
import com.qingcheng.campusmarket.dto.UserProfileVO;
import com.qingcheng.campusmarket.dto.UserUpdateRequest;
import com.qingcheng.campusmarket.entity.User;
import com.qingcheng.campusmarket.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public User getById(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        return user;
    }

    public UserProfileVO profile(Long id) {
        UserProfileVO profile = userMapper.findProfile(id);
        if (profile == null) {
            throw new BizException(404, "用户不存在");
        }
        return profile;
    }

    @Transactional
    public UserProfileVO update(Long userId, UserUpdateRequest request) {
        User user = getById(userId);
        user.setNickname(request.getNickname().trim());
        user.setAvatar(request.getAvatar());
        user.setStudentNo(trim(request.getStudentNo()));
        user.setSchool(trim(request.getSchool()));
        user.setCollege(trim(request.getCollege()));
        user.setPhone(trim(request.getPhone()));
        user.setEmail(trim(request.getEmail()));
        userMapper.updateProfile(user);
        return profile(userId);
    }

    @Transactional
    public void changePassword(Long userId, PasswordRequest request) {
        User user = getById(userId);
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        if (request.getOldPassword().equals(request.getNewPassword())) {
            throw new BizException("新密码不能与原密码相同");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(request.getNewPassword()));
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}

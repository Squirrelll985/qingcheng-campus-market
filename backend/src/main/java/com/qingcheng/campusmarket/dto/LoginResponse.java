package com.qingcheng.campusmarket.dto;

import com.qingcheng.campusmarket.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private User user;
}

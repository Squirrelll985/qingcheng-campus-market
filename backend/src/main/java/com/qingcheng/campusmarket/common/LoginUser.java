package com.qingcheng.campusmarket.common;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginUser {
    private Long id;
    private String nickname;
    private String role;
}

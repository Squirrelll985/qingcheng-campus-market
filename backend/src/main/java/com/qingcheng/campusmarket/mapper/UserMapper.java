package com.qingcheng.campusmarket.mapper;

import com.qingcheng.campusmarket.dto.UserProfileVO;
import com.qingcheng.campusmarket.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {

    User findByUsername(@Param("username") String username);

    User findById(@Param("id") Long id);

    int countByUsername(@Param("username") String username);

    int countByStudentNo(@Param("studentNo") String studentNo);

    int insert(User user);

    int updateProfile(User user);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int updateCredit(@Param("id") Long id, @Param("delta") int delta);

    List<User> page(@Param("keyword") String keyword,
                    @Param("status") Integer status,
                    @Param("offset") int offset,
                    @Param("limit") int limit);

    long countPage(@Param("keyword") String keyword, @Param("status") Integer status);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updateVerified(@Param("id") Long id, @Param("verified") Integer verified);

    UserProfileVO findProfile(@Param("id") Long id);
}

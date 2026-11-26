package com.qingcheng.campusmarket.mapper;

import com.qingcheng.campusmarket.entity.SystemConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ConfigMapper {

    List<SystemConfig> listAll();

    SystemConfig findByKey(@Param("key") String key);

    int updateValue(@Param("key") String key, @Param("value") String value);
}

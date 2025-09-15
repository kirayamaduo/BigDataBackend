package com.cdut.healthdatabackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cdut.healthdatabackend.pojo.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
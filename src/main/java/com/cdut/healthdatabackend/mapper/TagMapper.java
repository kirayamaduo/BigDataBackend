package com.cdut.healthdatabackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cdut.healthdatabackend.pojo.Tag;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {
}
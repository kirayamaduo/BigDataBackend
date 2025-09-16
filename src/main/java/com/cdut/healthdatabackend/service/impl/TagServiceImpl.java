package com.cdut.healthdatabackend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cdut.healthdatabackend.mapper.TagMapper;
import com.cdut.healthdatabackend.pojo.Tag;
import com.cdut.healthdatabackend.service.TagService;
import org.springframework.stereotype.Service;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {
}
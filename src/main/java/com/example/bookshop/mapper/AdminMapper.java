package com.example.bookshop.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bookshop.entity.Admin;

@Mapper
public interface AdminMapper extends BaseMapper<Admin> {
}

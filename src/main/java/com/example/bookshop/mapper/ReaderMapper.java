package com.example.bookshop.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bookshop.entity.Reader;

@Mapper
public interface ReaderMapper extends BaseMapper<Reader> {
}

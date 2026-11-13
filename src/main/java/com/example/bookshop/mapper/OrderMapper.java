package com.example.bookshop.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bookshop.entity.Orders;

@Mapper
public interface OrderMapper extends BaseMapper<Orders> {
}

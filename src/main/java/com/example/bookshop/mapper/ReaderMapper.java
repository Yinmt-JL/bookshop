package com.example.bookshop.mapper;

import java.math.BigDecimal;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bookshop.entity.Reader;

@Mapper
public interface ReaderMapper extends BaseMapper<Reader> {

    /**
     * 条件扣减余额：余额足够时才扣减，返回受影响行数。
     * 0 表示余额不足（调用方应抛业务异常并让事务回滚）。
     */
    @Update("UPDATE reader SET balance = balance - #{amount}, "
            + "updated_at = datetime('now', 'localtime') "
            + "WHERE id = #{readerId} AND balance >= #{amount}")
    int deductBalance(@Param("readerId") Long readerId, @Param("amount") BigDecimal amount);
}

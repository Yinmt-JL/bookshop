package com.example.bookshop.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bookshop.entity.Book;

@Mapper
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 条件扣减库存：库存足够且处于上架状态时才扣减。
     * 返回受影响行数，0 表示库存不足或已下架（调用方应抛业务异常）。
     *
     * <p>用于结算，阶段四使用；阶段三先定义好接口。</p>
     */
    @Update("UPDATE book SET stock = stock - #{quantity}, "
            + "updated_at = datetime('now', 'localtime') "
            + "WHERE id = #{bookId} AND stock >= #{quantity} AND status = 1")
    int deductStock(@Param("bookId") Long bookId, @Param("quantity") int quantity);
}

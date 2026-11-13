package com.example.bookshop.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bookshop.entity.CartItem;
import com.example.bookshop.vo.CartItemVO;

@Mapper
public interface CartMapper extends BaseMapper<CartItem> {

    /**
     * 查询某读者的购物车明细，联表带出图书信息。
     * 下架图书也一并返回，便于在购物车里提示用户并阻止结算。
     */
    @Select("""
            SELECT c.id            AS itemId,
                   c.book_id       AS bookId,
                   c.quantity      AS quantity,
                   b.title         AS title,
                   b.author        AS author,
                   b.price         AS price,
                   b.stock         AS stock,
                   b.status        AS bookStatus,
                   b.cover_url     AS coverUrl
            FROM cart_item c
            JOIN book b ON b.id = c.book_id
            WHERE c.reader_id = #{readerId}
            ORDER BY c.created_at DESC, c.id DESC
            """)
    List<CartItemVO> selectDetailByReader(@Param("readerId") Long readerId);

    /** 购物车商品总件数（用于导航角标） */
    @Select("SELECT COALESCE(SUM(quantity), 0) FROM cart_item WHERE reader_id = #{readerId}")
    int sumQuantityByReader(@Param("readerId") Long readerId);

    /** 清空某读者购物车 */
    @org.apache.ibatis.annotations.Delete("DELETE FROM cart_item WHERE reader_id = #{readerId}")
    int deleteByReader(@Param("readerId") Long readerId);
}

package com.example.bookshop.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.bookshop.vo.OrderVO;

/**
 * 结算与订单业务。
 */
public interface OrderService {

    /**
     * 结算支付：校验库存与余额 → 扣库存 → 扣余额 → 写订单与明细 → 清空购物车。
     * 全程一个事务，任一步失败整体回滚。
     */
    OrderVO checkout(Long readerId);

    /** 读者的订单分页（倒序） */
    IPage<OrderVO> pageForReader(Long readerId, long pageNo, long pageSize);

    /** 按订单号查询，校验归属；不存在或无权限抛异常 */
    OrderVO getByOrderNo(Long readerId, String orderNo);

    /** 管理端全部订单分页 */
    IPage<OrderVO> pageForAdmin(String keyword, long pageNo, long pageSize);

    /** 管理端按订单号查询（不校验归属） */
    OrderVO getByOrderNoForAdmin(String orderNo);

    /** 订单明细 */
    List<com.example.bookshop.entity.OrderItem> listItems(Long orderId);
}

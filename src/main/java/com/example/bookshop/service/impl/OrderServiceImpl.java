package com.example.bookshop.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bookshop.common.BusinessException;
import com.example.bookshop.common.ResultCode;
import com.example.bookshop.entity.OrderItem;
import com.example.bookshop.entity.Orders;
import com.example.bookshop.entity.Reader;
import com.example.bookshop.mapper.BookMapper;
import com.example.bookshop.mapper.CartMapper;
import com.example.bookshop.mapper.OrderItemMapper;
import com.example.bookshop.mapper.OrderMapper;
import com.example.bookshop.mapper.ReaderMapper;
import com.example.bookshop.service.OrderService;
import com.example.bookshop.vo.CartItemVO;
import com.example.bookshop.vo.OrderVO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter ORDER_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final long MAX_PAGE_SIZE = 100;

    private final CartMapper cartMapper;
    private final BookMapper bookMapper;
    private final ReaderMapper readerMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO checkout(Long readerId) {
        List<CartItemVO> cart = cartMapper.selectDetailByReader(readerId);
        if (cart.isEmpty()) {
            throw new BusinessException(ResultCode.CART_EMPTY, "购物车为空，无法结算");
        }

        // 1. 先做一次可读性校验，给出精确的中文提示（真正的并发保障靠后面的条件 UPDATE）
        for (CartItemVO item : cart) {
            if (item.isOffShelf()) {
                throw new BusinessException(ResultCode.STOCK_SHORT,
                        "《" + item.getTitle() + "》已下架，请从购物车移除后再结算");
            }
            if (item.isOverStock()) {
                throw new BusinessException(ResultCode.STOCK_SHORT,
                        "《" + item.getTitle() + "》库存不足，仅剩 " + item.getStock() + " 件");
            }
        }

        // 2. 金额以数据库价格为准，绝不接收前端传入的金额
        BigDecimal total = BigDecimal.ZERO;
        for (CartItemVO item : cart) {
            total = total.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        total = total.setScale(2, RoundingMode.HALF_UP);

        // 3. 余额校验
        Reader reader = readerMapper.selectById(readerId);
        if (reader == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "登录状态异常，请重新登录");
        }
        if (reader.getBalance().compareTo(total) < 0) {
            BigDecimal lack = total.subtract(reader.getBalance()).setScale(2, RoundingMode.HALF_UP);
            throw new BusinessException(ResultCode.BALANCE_NOT_ENOUGH,
                    "余额不足，还需 ¥" + lack + "，当前余额 ¥"
                            + reader.getBalance().setScale(2, RoundingMode.HALF_UP));
        }

        // 4. 逐本条件扣库存：影响行数 0 说明库存不足或已下架，直接抛异常回滚
        for (CartItemVO item : cart) {
            int affected = bookMapper.deductStock(item.getBookId(), item.getQuantity());
            if (affected == 0) {
                throw new BusinessException(ResultCode.STOCK_SHORT,
                        "《" + item.getTitle() + "》库存不足或已下架，请调整购物车后重试");
            }
        }

        // 5. 条件扣余额
        int paid = readerMapper.deductBalance(readerId, total);
        if (paid == 0) {
            throw new BusinessException(ResultCode.BALANCE_NOT_ENOUGH, "余额不足，支付失败");
        }

        // 6. 写订单主表
        Orders order = new Orders();
        order.setOrderNo(nextOrderNo());
        order.setReaderId(readerId);
        order.setTotalAmount(total);
        order.setStatus(Orders.STATUS_PAID);
        order.setPayTime(LocalDateTime.now());
        orderMapper.insert(order);

        // 7. 写订单明细（书名与单价快照）
        List<OrderItem> items = new ArrayList<>();
        for (CartItemVO item : cart) {
            OrderItem oi = new OrderItem();
            oi.setOrderId(order.getId());
            oi.setBookId(item.getBookId());
            oi.setBookTitle(item.getTitle());
            oi.setUnitPrice(item.getPrice());
            oi.setQuantity(item.getQuantity());
            oi.setSubtotal(item.getSubtotal().setScale(2, RoundingMode.HALF_UP));
            orderItemMapper.insert(oi);
            items.add(oi);
        }

        // 8. 清空购物车
        cartMapper.deleteByReader(readerId);

        OrderVO vo = toVO(order);
        vo.setItems(items);
        return vo;
    }

    @Override
    public IPage<OrderVO> pageForReader(Long readerId, long pageNo, long pageSize) {
        Page<Orders> page = newPage(pageNo, pageSize);
        IPage<Orders> result = orderMapper.selectPage(page, new LambdaQueryWrapper<Orders>()
                .eq(Orders::getReaderId, readerId)
                .orderByDesc(Orders::getId));
        return result.convert(this::toVOWithItems);
    }

    @Override
    public OrderVO getByOrderNo(Long readerId, String orderNo) {
        Orders order = findByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "订单不存在");
        }
        if (!readerId.equals(order.getReaderId())) {
            // 不区分"不存在"与"不属于你"，避免探测他人订单号
            throw new BusinessException(ResultCode.FORBIDDEN, "无权查看该订单");
        }
        return toVOWithItems(order);
    }

    @Override
    public IPage<OrderVO> pageForAdmin(String keyword, long pageNo, long pageSize) {
        Page<Orders> page = newPage(pageNo, pageSize);
        LambdaQueryWrapper<Orders> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.like(Orders::getOrderNo, keyword.trim());
        }
        qw.orderByDesc(Orders::getId);
        return orderMapper.selectPage(page, qw).convert(this::toVOWithItems);
    }

    @Override
    public OrderVO getByOrderNoForAdmin(String orderNo) {
        Orders order = findByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "订单不存在");
        }
        return toVOWithItems(order);
    }

    @Override
    public List<OrderItem> listItems(Long orderId) {
        return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId)
                .orderByAsc(OrderItem::getId));
    }

    private Orders findByOrderNo(String orderNo) {
        if (!StringUtils.hasText(orderNo)) {
            return null;
        }
        return orderMapper.selectOne(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getOrderNo, orderNo.trim()));
    }

    private OrderVO toVO(Orders order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setStatus(order.getStatus());
        vo.setPayTime(order.getPayTime());
        vo.setCreatedAt(order.getCreatedAt());
        return vo;
    }

    private OrderVO toVOWithItems(Orders order) {
        OrderVO vo = toVO(order);
        vo.setItems(listItems(order.getId()));
        return vo;
    }

    /** 订单号：BO + 时间 + 4 位随机数，冲突时重试 */
    private String nextOrderNo() {
        for (int i = 0; i < 5; i++) {
            String candidate = "BO" + LocalDateTime.now().format(ORDER_FMT)
                    + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
            long exists = orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                    .eq(Orders::getOrderNo, candidate));
            if (exists == 0) {
                return candidate;
            }
        }
        throw new BusinessException(ResultCode.SYSTEM_ERROR, "订单号生成失败，请重试");
    }

    private Page<Orders> newPage(long pageNo, long pageSize) {
        long safePageNo = Math.max(pageNo, 1);
        long safePageSize = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        return new Page<>(safePageNo, safePageSize);
    }
}

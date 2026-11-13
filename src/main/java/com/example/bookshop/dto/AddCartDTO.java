package com.example.bookshop.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

/**
 * 加入购物车 / 修改数量的入参。
 */
@Data
public class AddCartDTO {

    @NotNull(message = "缺少图书编号")
    private Long bookId;

    @NotNull(message = "请输入数量")
    @Min(value = 1, message = "数量至少为 1")
    @Max(value = 99, message = "单本最多 99 件")
    private Integer quantity;
}

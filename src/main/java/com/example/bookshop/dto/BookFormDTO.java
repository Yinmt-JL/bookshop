package com.example.bookshop.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

/**
 * 后台图书新增 / 编辑表单。
 */
@Data
public class BookFormDTO {

    /** 编辑时存在，新增时为空 */
    private Long id;

    @NotBlank(message = "请输入书名")
    @Size(max = 200, message = "书名最多 200 个字符")
    private String title;

    @Size(max = 100, message = "作者最多 100 个字符")
    private String author;

    @Size(max = 100, message = "出版社最多 100 个字符")
    private String publisher;

    @Size(max = 20, message = "ISBN 最多 20 个字符")
    private String isbn;

    @Size(max = 50, message = "分类最多 50 个字符")
    private String category;

    @NotNull(message = "请输入价格")
    @DecimalMin(value = "0.01", message = "价格必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "价格最多 8 位整数、2 位小数")
    private BigDecimal price;

    @NotNull(message = "请输入库存数量")
    @Min(value = 0, message = "库存不能为负数")
    @Max(value = 99999, message = "库存不能超过 99999")
    private Integer stock;

    @Size(max = 255, message = "封面地址最多 255 个字符")
    private String coverUrl;

    @Size(max = 500, message = "简介最多 500 个字符")
    private String description;

    /** 1 上架 0 下架 */
    @NotNull(message = "请选择上架状态")
    private Integer status;

    /** 由 Book 实体转换而来，供编辑页回显 */
    public static BookFormDTO from(com.example.bookshop.entity.Book book) {
        BookFormDTO dto = new BookFormDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setPublisher(book.getPublisher());
        dto.setIsbn(book.getIsbn());
        dto.setCategory(book.getCategory());
        dto.setPrice(book.getPrice());
        dto.setStock(book.getStock());
        dto.setCoverUrl(book.getCoverUrl());
        dto.setDescription(book.getDescription());
        dto.setStatus(book.getStatus());
        return dto;
    }
}

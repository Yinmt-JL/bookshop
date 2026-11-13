package com.example.bookshop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.bookshop.dto.BookFormDTO;
import com.example.bookshop.entity.Book;

/**
 * 图书业务。前台只读上架图书，后台可读写全部图书。
 */
public interface BookService {

    /**
     * 前台图书分页（仅上架）。
     *
     * @param keyword 书名 / 作者 / 分类 模糊关键字，可为空
     */
    IPage<Book> pageOnShelf(String keyword, long pageNo, long pageSize);

    /**
     * 后台图书分页（含下架）。
     *
     * @param keyword 书名 / 作者 / 分类 模糊关键字，可为空
     * @param status  上架状态筛选，null 表示全部
     */
    IPage<Book> pageForAdmin(String keyword, Integer status, long pageNo, long pageSize);

    /** 按 id 查询，不存在抛 404 */
    Book getRequired(Long id);

    /** 新增图书，返回新 id */
    Long create(BookFormDTO form);

    /** 编辑图书 */
    void update(Long id, BookFormDTO form);

    /** 删除图书 */
    void delete(Long id);

    /** 切换上架 / 下架，返回切换后的状态 */
    int toggleStatus(Long id);

    /** 管理端统计：图书总数、在售数、缺货数 */
    long[] countSummary();
}

package com.example.bookshop.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bookshop.common.BusinessException;
import com.example.bookshop.common.ResultCode;
import com.example.bookshop.dto.BookFormDTO;
import com.example.bookshop.entity.Book;
import com.example.bookshop.mapper.BookMapper;
import com.example.bookshop.service.BookService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    /** 每页条数上限，防止前端传入超大值拖慢查询 */
    private static final long MAX_PAGE_SIZE = 100;

    private final BookMapper bookMapper;

    @Override
    public IPage<Book> pageOnShelf(String keyword, long pageNo, long pageSize) {
        LambdaQueryWrapper<Book> qw = keywordWrapper(keyword)
                .eq(Book::getStatus, Book.STATUS_ON)
                .orderByDesc(Book::getUpdatedAt)
                .orderByDesc(Book::getId);
        return bookMapper.selectPage(newPage(pageNo, pageSize), qw);
    }

    @Override
    public IPage<Book> pageForAdmin(String keyword, Integer status, long pageNo, long pageSize) {
        LambdaQueryWrapper<Book> qw = keywordWrapper(keyword)
                .eq(status != null, Book::getStatus, status)
                .orderByDesc(Book::getUpdatedAt)
                .orderByDesc(Book::getId);
        return bookMapper.selectPage(newPage(pageNo, pageSize), qw);
    }

    @Override
    public Book getRequired(Long id) {
        Book book = id == null ? null : bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "图书不存在或已被删除");
        }
        return book;
    }

    @Override
    @Transactional
    public Long create(BookFormDTO form) {
        Book book = new Book();
        applyForm(book, form);
        bookMapper.insert(book);
        return book.getId();
    }

    @Override
    @Transactional
    public void update(Long id, BookFormDTO form) {
        Book book = getRequired(id);
        applyForm(book, form);
        book.setId(id);
        bookMapper.updateById(book);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Book book = getRequired(id);
        // 订单明细保存了书名与单价快照，删除图书不影响历史订单
        bookMapper.deleteById(book.getId());
    }

    @Override
    @Transactional
    public int toggleStatus(Long id) {
        Book book = getRequired(id);
        int next = book.isOnShelf() ? Book.STATUS_OFF : Book.STATUS_ON;
        Book patch = new Book();
        patch.setId(book.getId());
        patch.setStatus(next);
        bookMapper.updateById(patch);
        return next;
    }

    @Override
    public long[] countSummary() {
        long total = bookMapper.selectCount(null);
        long onShelf = bookMapper.selectCount(new LambdaQueryWrapper<Book>()
                .eq(Book::getStatus, Book.STATUS_ON));
        long soldOut = bookMapper.selectCount(new LambdaQueryWrapper<Book>()
                .eq(Book::getStatus, Book.STATUS_ON)
                .le(Book::getStock, 0));
        return new long[] { total, onShelf, soldOut };
    }

    /** 书名 / 作者 / 分类 三字段模糊匹配 */
    private LambdaQueryWrapper<Book> keywordWrapper(String keyword) {
        LambdaQueryWrapper<Book> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            qw.and(w -> w.like(Book::getTitle, kw)
                    .or().like(Book::getAuthor, kw)
                    .or().like(Book::getCategory, kw));
        }
        return qw;
    }

    private Page<Book> newPage(long pageNo, long pageSize) {
        long safePageNo = Math.max(pageNo, 1);
        long safePageSize = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        return new Page<>(safePageNo, safePageSize);
    }

    private void applyForm(Book book, BookFormDTO form) {
        book.setTitle(form.getTitle().trim());
        book.setAuthor(trimToNull(form.getAuthor()));
        book.setPublisher(trimToNull(form.getPublisher()));
        book.setIsbn(trimToNull(form.getIsbn()));
        book.setCategory(trimToNull(form.getCategory()));
        book.setPrice(form.getPrice());
        book.setStock(form.getStock());
        book.setCoverUrl(trimToNull(form.getCoverUrl()));
        book.setDescription(trimToNull(form.getDescription()));
        book.setStatus(form.getStatus());
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    /** 供测试与调试使用：按关键字返回全部匹配（不分页） */
    List<Book> listByKeyword(String keyword) {
        return bookMapper.selectList(keywordWrapper(keyword));
    }
}

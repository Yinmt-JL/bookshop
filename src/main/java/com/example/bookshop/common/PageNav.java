package com.example.bookshop.common;

import java.util.ArrayList;
import java.util.List;

/**
 * 分页导航条模型：把当前页与总页数换算成"要显示哪些页码"，
 * 中间用 {@code null} 表示省略号。
 *
 * <p>示例：当前 5、总 20、窗口 2 → [1, null, 3, 4, 5, 6, 7, null, 20]</p>
 */
public final class PageNav {

    private final long current;
    private final long totalPages;
    private final List<Long> items;

    private PageNav(long current, long totalPages, List<Long> items) {
        this.current = current;
        this.totalPages = totalPages;
        this.items = items;
    }

    public static PageNav of(long current, long totalPages) {
        return of(current, totalPages, 2);
    }

    public static PageNav of(long current, long totalPages, int window) {
        long safeTotal = Math.max(totalPages, 1);
        long safeCurrent = Math.min(Math.max(current, 1), safeTotal);
        List<Long> items = new ArrayList<>();
        if (safeTotal <= 7) {
            for (long i = 1; i <= safeTotal; i++) {
                items.add(i);
            }
            return new PageNav(safeCurrent, safeTotal, items);
        }
        items.add(1L);
        long start = Math.max(2, safeCurrent - window);
        long end = Math.min(safeTotal - 1, safeCurrent + window);
        if (start > 2) {
            items.add(null);
        }
        for (long i = start; i <= end; i++) {
            items.add(i);
        }
        if (end < safeTotal - 1) {
            items.add(null);
        }
        items.add(safeTotal);
        return new PageNav(safeCurrent, safeTotal, items);
    }

    public long getCurrent() {
        return current;
    }

    public long getTotalPages() {
        return totalPages;
    }

    public List<Long> getItems() {
        return items;
    }

    public boolean isHasPrev() {
        return current > 1;
    }

    public boolean isHasNext() {
        return current < totalPages;
    }

    public long getPrev() {
        return Math.max(1, current - 1);
    }

    public long getNext() {
        return Math.min(totalPages, current + 1);
    }

    /** 总页数大于 1 时才需要显示分页条 */
    public boolean isVisible() {
        return totalPages > 1;
    }
}

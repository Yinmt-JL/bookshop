package com.example.bookshop.common.handler;

import java.time.LocalDateTime;

import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;

/**
 * SQLite 不支持 ON UPDATE CURRENT_TIMESTAMP，由该填充器维护 created_at / updated_at。
 * 实体字段需标注：
 * <pre>
 * &#64;TableField(fill = FieldFill.INSERT)        private LocalDateTime createdAt;
 * &#64;TableField(fill = FieldFill.INSERT_UPDATE) private LocalDateTime updatedAt;
 * </pre>
 */
@Component
public class TimeMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        strictInsertFill(metaObject, "createdAt", LocalDateTime.class, now);
        strictInsertFill(metaObject, "updatedAt", LocalDateTime.class, now);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        strictUpdateFill(metaObject, "updatedAt", LocalDateTime.class, LocalDateTime.now());
    }
}

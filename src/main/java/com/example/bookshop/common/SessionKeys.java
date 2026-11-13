package com.example.bookshop.common;

/**
 * Session 中登录态对象的键名。读者与管理员互不串用。
 */
public final class SessionKeys {

    /** 读者登录态，值为 Reader 对象 */
    public static final String READER = "SESSION_READER";

    /** 管理员登录态，值为 Admin 对象 */
    public static final String ADMIN = "SESSION_ADMIN";

    private SessionKeys() {
    }
}

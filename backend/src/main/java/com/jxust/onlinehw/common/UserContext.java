package com.jxust.onlinehw.common;

/**
 * 登录用户上下文，由 AuthInterceptor 在请求开始时写入，请求结束时清理
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long id() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getId();
    }

    public static String role() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getRole();
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(role());
    }

    public static boolean isTeacher() {
        return "TEACHER".equals(role());
    }

    public static boolean isStudent() {
        return "STUDENT".equals(role());
    }

    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new BizException(403, "仅管理员可执行该操作");
        }
    }

    public static void requireTeacherOrAdmin() {
        if (!isAdmin() && !isTeacher()) {
            throw new BizException(403, "仅教师或管理员可执行该操作");
        }
    }

    public static void clear() {
        HOLDER.remove();
    }
}

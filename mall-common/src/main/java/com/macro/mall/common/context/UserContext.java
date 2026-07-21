package com.macro.mall.common.context;

/**
 * 用户上下文（对齐苍穹外卖 BaseContext）。
 * 注意：Gateway 是 WebFlux，不能用 ThreadLocal；下游 Servlet 服务可用本类。
 */
public final class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME = new ThreadLocal<>();
    private static final ThreadLocal<String> CLIENT_TYPE = new ThreadLocal<>();

    private UserContext() {
    }

    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    public static Long getUserId() {
        return USER_ID.get();
    }

    public static void setUsername(String username) {
        USERNAME.set(username);
    }

    public static String getUsername() {
        return USERNAME.get();
    }

    public static void setClientType(String clientType) {
        CLIENT_TYPE.set(clientType);
    }

    public static String getClientType() {
        return CLIENT_TYPE.get();
    }

    public static void clear() {
        USER_ID.remove();
        USERNAME.remove();
        CLIENT_TYPE.remove();
    }
}

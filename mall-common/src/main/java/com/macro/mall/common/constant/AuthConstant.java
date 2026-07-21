package com.macro.mall.common.constant;

/**
 * 鉴权相关常量
 */
public final class AuthConstant {

    private AuthConstant() {
    }

    /** 请求头中的 JWT 字段名（与苍穹外卖类似，统一用 Authorization） */
    public static final String JWT_TOKEN_HEADER = "Authorization";

    /** Bearer 前缀 */
    public static final String JWT_TOKEN_PREFIX = "Bearer ";

    /** 网关校验通过后，向下传递用户名的请求头 */
    public static final String USER_HEADER = "X-User-Name";

    /** 网关校验通过后，向下传递用户 ID 的请求头 */
    public static final String USER_ID_HEADER = "X-User-Id";

    /** JWT 密钥（学习项目写死；生产应放配置中心） */
    public static final String JWT_SECRET = "mall-swarm-meng-secret-key-2026";

    /** token 有效期：24 小时 */
    public static final long JWT_EXPIRATION = 24 * 60 * 60 * 1000L;

    /** JWT claim：用户名 */
    public static final String CLAIM_USERNAME = "username";

    /** JWT claim：用户 ID */
    public static final String CLAIM_USER_ID = "userId";

    /** JWT claim：客户端类型 ADMIN / PORTAL */
    public static final String CLAIM_CLIENT_TYPE = "clientType";

    public static final String CLIENT_ADMIN = "ADMIN";
    public static final String CLIENT_PORTAL = "PORTAL";

    /** 网关向下传递客户端类型 */
    public static final String CLIENT_TYPE_HEADER = "X-Client-Type";
}

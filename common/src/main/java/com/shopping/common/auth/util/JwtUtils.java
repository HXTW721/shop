package com.shopping.common.auth.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

import java.util.Date;

public class JwtUtils {

    public static final int MINUTE = 60 * 1000;

    /**
     * 过期时间
     */
    public static final int EXPIRE_TIME = 60 * MINUTE * 24;

    public static final String CLAIM_KEY_USERID = "userId";
    public static final String CLAIM_KEY_USERNAME = "userName";
    public static final String CLAIM_KEY_ROLE = "role";

    private static final String SECRET = "Token-SECRET-EMALL";
    private static final String TOKEN_HEADER = "Authorization";

    private JwtUtils() {
    }

    /**
     * 生成签名
     * @param userName 用户名
     * @param userId 用户ID
     * @param role 用户角色
     * @return 加密的token
     */
    public static String sign(String userName, String userId, String role) {
        // token 过期时间为24小时
        Date date = new Date(System.currentTimeMillis() + EXPIRE_TIME);
        Algorithm algorithm = Algorithm.HMAC256(SECRET);
        // 附带userId和UserName信息
        return JWT.create()
                .withClaim(CLAIM_KEY_USERNAME, userName)
                .withClaim(CLAIM_KEY_USERID, userId)
                .withClaim(CLAIM_KEY_ROLE, role)
                .withExpiresAt(date)
                .sign(algorithm);
    }

    /**
     * 校验token是否正确
     * @param token 密钥
     * @param userId 用户ID
     * @return 是否正确
     */
    public static boolean verify(String token, String userId) {
        try {
            // 根据密码生成JWT效验器
            Algorithm algorithm = Algorithm.HMAC256(SECRET);
            JWTVerifier verifier = JWT.require(algorithm)
                    .withClaim(CLAIM_KEY_USERID, userId)
                    .build();
            // 效验TOKEN
            verifier.verify(token);
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    /**
     * 校验token是否正确（不验证用户ID）
     * @param token 密钥
     * @return 是否正确
     */
    public static boolean verify(String token) {
        try {
            // 根据密码生成JWT效验器
            Algorithm algorithm = Algorithm.HMAC256(SECRET);
            JWTVerifier verifier = JWT.require(algorithm).build();
            // 效验TOKEN
            verifier.verify(token);
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    /**
     * 获得token中的信息无需secret解密也能获得
     * @param token token
     * @return token中包含的用户ID
     */
    public static String getUserId(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            return jwt.getClaim(CLAIM_KEY_USERID).asString();
        } catch (JWTDecodeException e) {
            return null;
        }
    }

    /**
     * 获得token中的信息无需secret解密也能获得
     * @param token token
     * @return token中包含的用户名
     */
    public static String getUserName(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            return jwt.getClaim(CLAIM_KEY_USERNAME).asString();
        } catch (JWTDecodeException e) {
            return null;
        }
    }

    /**
     * 获得token中的信息无需secret解密也能获得
     * @param token token
     * @return token中包含的用户角色
     */
    public static String getUserRole(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            return jwt.getClaim(CLAIM_KEY_ROLE).asString();
        } catch (JWTDecodeException e) {
            return null;
        }
    }

    /**
     * 获得token中的用户角色（getUserRole的别名）
     * @param token token
     * @return token中包含的用户角色
     */
    public static String getRole(String token) {
        return getUserRole(token);
    }

    /**
     * 根据request中的token获取用户账号
     * @param request HttpServletRequest
     * @return 用户ID
     * @throws Exception token解析失败时抛出异常
     */
    public static String getUserId(HttpServletRequest request) throws Exception {
        String accessToken = request.getHeader(TOKEN_HEADER);
        String account = getUserId(accessToken);
        if (StringUtils.isEmpty(account)) {
            throw new Exception("token解析失败");
        }
        return account;
    }
}
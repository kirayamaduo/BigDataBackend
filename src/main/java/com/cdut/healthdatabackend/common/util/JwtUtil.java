package com.cdut.healthdatabackend.common.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.cdut.healthdatabackend.pojo.User;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {

    // 密钥，用于签名。这个值应该非常复杂且保密，最好是从配置文件中读取。
    // 为了演示，我们先硬编码在这里。
    private static final String SECRET_KEY = "your-very-secret-and-long-enough-key-!@#$%^&*()";

    // Token 的签发者
    private static final String ISSUER = "HealthDataPlatform";

    // Token 的有效时间（毫秒），这里设置为24小时
    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000;

    /**
     * 根据用户信息和角色列表生成 Token
     *
     * @param user 用户实体
     * @param roleCodes 角色代码列表 (例如 ["ANALYST", "RESEARCHER"])
     * @return 生成的 JWT Token
     */
    public String generateToken(User user, List<String> roleCodes) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION_TIME);

        // 使用 HMAC256 算法进行签名
        Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);

        return JWT.create()
                .withIssuer(ISSUER) // 签发者
                .withSubject(user.getUserId().toString()) // 将用户ID作为主题
                .withClaim("username", user.getUserName()) // 可以自定义添加一些非敏感信息
                .withClaim("roles", roleCodes) // 【新增】将角色列表存入Token
                .withIssuedAt(now) // 签发时间
                .withExpiresAt(expiryDate) // 过期时间
                .sign(algorithm); // 签名
    }

    /**
     * 验证 Token 是否有效
     *
     * @param token 客户端传入的 Token
     * @return 如果验证成功，返回解码后的 JWT 对象；否则抛出异常
     */
    public DecodedJWT validateToken(String token) throws JWTVerificationException {
        Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);
        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer(ISSUER)
                .build();
        return verifier.verify(token);
    }

    /**
     * 从 Token 中提取用户ID
     *
     * @param decodedJWT 解码后的 JWT 对象
     * @return 用户ID
     */
    public String getUserIdFromToken(DecodedJWT decodedJWT) {
        return decodedJWT.getSubject();
    }
}
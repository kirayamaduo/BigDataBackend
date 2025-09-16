package com.cdut.healthdatabackend.common.config.filter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.cdut.healthdatabackend.common.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. 从请求头中获取 Token
        String authHeader = request.getHeader("Authorization");

        // 2. 检查 Token 是否存在且格式正确 (Bearer <token>)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // 如果没有Token，直接放行，由后续的Spring Security配置决定是否拦截
            return;
        }

        String token = authHeader.substring(7); // 截取 "Bearer " 后的部分

        try {
            // 3. 验证 Token
            DecodedJWT decodedJWT = jwtUtil.validateToken(token);
            String userId = jwtUtil.getUserIdFromToken(decodedJWT);

            // 4. 如果验证成功，构建一个认证对象，并将其设置到 Spring Security 的上下文中
            if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // 注意：这里的 User 是 Spring Security 的 UserDetails 对象，不是我们自己的 User 实体
                // 第三个参数是权限列表，我们暂时留空，后续可以根据角色信息填充
                UserDetails userDetails = new User(userId, "", new ArrayList<>());

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (JWTVerificationException e) {
            // Token 验证失败（例如：过期、签名不匹配），这里不做处理，请求将因为没有认证信息而被后续的Security配置拒绝
            // 可以在这里记录日志
            logger.warn("JWT token validation failed: " + e.getMessage());
        }

        // 5. 继续执行后续的过滤器链
        filterChain.doFilter(request, response);
    }
}
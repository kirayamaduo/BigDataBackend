package com.cdut.healthdatabackend.common.config;

import com.cdut.healthdatabackend.common.config.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // 【修改】移除了 passwordEncoder() 方法

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. 【修改】启用并配置CORS
                .cors(withDefaults())

                // 2. 关闭 CSRF 防护
                .csrf(csrf -> csrf.disable())

                // 3. 配置 Session 管理策略为无状态 (STATELESS)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 4. 配置URL的授权规则
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/*.ico",
                                "/*.png",
                                "/assets/**",
                                "/images/**",
                                "/api/auth/**"//保留原有的登陆API权限
                        ).permitAll()
                        .anyRequest().authenticated()
                )

                // 5. 将自定义的 JWT 过滤器添加到 Spring Security 过滤器链中
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 【新增】创建 CorsConfigurationSource Bean 来定义CORS规则
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 允许来自前端开发服务器(Vite)的请求
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173")); // 假设您的Vite开发服务器运行在5173端口
        // 允许所有请求方法 (GET, POST, PUT, DELETE, etc.)
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 允许所有请求头
        configuration.setAllowedHeaders(Arrays.asList("*"));
        // 允许携带凭证 (例如 cookies, a uthorization headers)
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对所有 /api/** 路径下的请求应用此CORS配置
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}
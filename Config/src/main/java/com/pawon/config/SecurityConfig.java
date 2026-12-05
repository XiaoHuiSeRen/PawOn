package com.pawon.config;

import com.pawon.authorization.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Spring Security 配置
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 开启 CORS，使用下方 corsConfigurationSource
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // 放行预检请求
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // 放行接口
                        .requestMatchers(
                                "/auth/login",
                                "/auth/getCode",
                                "/auth/modifyPassword"
                        )
                        .permitAll()
                        // 放行静态资源或公开页面
                        .requestMatchers(
                                "/docs.html",
                                "/v3/api-docs/**",
                                "/v3/api-docs-ext",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/webjars/**",
                                "/favicon.ico",
                                "/species/getSpecies",
                                "/species/getSpeciesByName",
                                "/adoption/detail",
                                "/adoption/getAnimals",
                                "/adoption/detail/**",
                                "/sponsor/getPlanList"
                        ).permitAll()
                        // 其他所有请求都需要认证
                        .anyRequest()
                        .authenticated()
                );

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * CORS 配置源（Security 层生效）
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许的前端来源（用 pattern 才能和 allowCredentials=true 共存）
        config.setAllowedOriginPatterns(List.of("*"));
        // 允许的方法
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        // 允许的请求头（含 Authorization）
        config.setAllowedHeaders(List.of("*"));
        // 允许携带凭证（Cookie / Authorization）
        config.setAllowCredentials(true);
        // 预检结果缓存 1 小时
        config.setMaxAge(3600L);
        // 暴露给前端的响应头（如需前端读取 Authorization 等）
        config.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
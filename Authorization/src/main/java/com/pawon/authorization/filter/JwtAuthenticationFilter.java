package com.pawon.authorization.filter;

import com.pawon.authorization.Utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT 校验过滤器
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain
    ) throws ServletException, IOException {

        String token = request.getHeader("authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String tokenValue = token.substring(7);
        String id = null;

        try {
            // 解析id
            id = jwtUtil.extractUserId(tokenValue);
            logger.info("用户: " + id + "发起操作");
        } catch (Exception e) {
            writeUnauthorizedResponse(response, "Token 无效或已过期");
            return;
        }

        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            // 从 Token 直接提取权限列表
            List<SimpleGrantedAuthority> authorities = jwtUtil.extractAuthorities(Long.parseLong(id));

            // 构造 UserDetails
            UserDetails userDetails = User.withUsername(String.valueOf(id))
                    .password("")
                    .authorities(authorities)
                    .build();

            // 创建 Authentication 对象并存入 SecurityContext
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        chain.doFilter(request, response);
    }

    private void writeUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("{\"code\":401,\"message\":\"" + message + "\"}");
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getServletPath();
        return path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/webjars")
                || path.equals("/docs.html")
                || path.equals("/auth/login")
                || path.equals("/auth/getCode")
                || path.equals("/auth/modifyPassword")
                || path.equals("/species/getSpecies")
                || path.equals("/species/getSpeciesByName")
                || path.equals("/species/detail")
                || path.equals("/adoption/getAnimals")
                || path.equals("/adoption/detail/**")
                || path.equals("/sponsor/getPlanList")
                ;


    }
}
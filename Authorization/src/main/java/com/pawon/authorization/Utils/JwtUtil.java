package com.pawon.authorization.Utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * JWT 工具类（负责生成、解析、校验 Token）
 */
@Component
public class JwtUtil {

    // 密钥
    @Value("${jwt.secret}")
    private String secret;

    // 从配置文件读取过期时间（单位：毫秒）
    @Value("${jwt.expiration}")
    private Long expiration;

    @Autowired
    private GetPermissionsUtil getPermissionsUtil;

    /**
     * 生成签名密钥（基于 HMAC-SHA256 算法）
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 从 Token 中提取所有 Claims
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从 Token 中提取指定的 Claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * 提取ID
     */
    public String extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("id", String.class));
    }

    /**
     * 提取过期时间
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * 检查 Token 是否过期
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * 创建 Token（带额外 Claims 和过期时间）
     */
    private String createToken(Map<String, Object> claims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .claims(claims)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 校验 Token 是否有效（id匹配 + 未过期）
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        String username = extractUserId(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    /**
     * 仅校验 Token 是否过期
     */
    public Boolean isTokenValid(String token) {
        try {
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 生成 Token（包含id + 权限列表）
     */
    public String generateTokenWithIdAndPermissions(String id, List<String> roles) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);
        claims.put("id", id);
        return createToken(claims);
    }

    /**
     * 生成 Token（包含id）
     */
    public String generateTokenWithId(String id) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", id);
        return createToken(claims);
    }

    /**
     * 权限列表
     */
    public List<SimpleGrantedAuthority> extractAuthorities(Long id) {
        List<String> permissions = getPermissionsUtil.getPermissions(id);
        if (permissions == null) return Collections.emptyList();
        return permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }
}
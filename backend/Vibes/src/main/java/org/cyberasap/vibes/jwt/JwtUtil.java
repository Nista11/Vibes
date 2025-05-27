package org.cyberasap.vibes.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.cyberasap.vibes.domain.exception.CustomErrorCode;
import org.cyberasap.vibes.domain.exception.CustomException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {
    private static final long EXPIRE_DURATION = 365L * 24 * 60 * 60 * 1000; // 365 days

    public static String SECRET;

    @Value("${app.config.secret-key}")
    private void setSecretKey(String secret) {
        SECRET = secret;
    }

    public String generateAccessToken(String email) { // Use email as username
        Map<String, Object> claims = new HashMap<>();
        return createAccessToken(claims, email);
    }

    private String createAccessToken(Map<String, Object> claims, String email) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRE_DURATION))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public static String getEmailFromAuthorizationHeader(String header) throws CustomException  {
        if (header == null || !header.startsWith("Bearer ")) {
            throw new CustomException(CustomErrorCode.AUTH_INVALID_CREDENTIALS, "Bad credentials");
        }

        String token = header.substring(7);

        return Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}


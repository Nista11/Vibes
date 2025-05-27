package org.cyberasap.vibes.jwt;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.cyberasap.vibes.domain.entity.UserInfoDetails;
import org.cyberasap.vibes.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Date;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserInfoService userInfoService;
    private final JwtUtil jwtUtil;
    private static final long REFRESH_TOKEN_EXPIRE_DURATION = 365L * 24 * 60 * 60 * 1000; // 365 days

    @Autowired
    public JwtAuthFilter(UserInfoService userInfoService, JwtUtil jwtUtil) {
        this.userInfoService = userInfoService;
        this.jwtUtil = jwtUtil;
    }

    // when there are auth issues, it throws unhandled exception, and skips other logic
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        String refreshHeader = request.getHeader("X-Refresh-Token");

        if (authHeader != null && refreshHeader != null) {
            String accessToken = null;
            String refreshToken = null;
            String username = null;
            boolean accessTokenIsExpired = false;

            try {
                if (authHeader.startsWith("Bearer ")) {
                    accessToken = authHeader.substring(7);
                    try {
                        username = jwtUtil.extractUsername(accessToken);
                    } catch (ExpiredJwtException e) {
                        // at this point, the token is valid except the expiry date
                        // if it would be invalid (not properly signed for example) it would throw an error
                        username = e.getClaims().getSubject();
                        accessTokenIsExpired = true;
                    }

                    if (refreshHeader.startsWith("Token ")) {
                        refreshToken = refreshHeader.substring(6);
                    }
                }

                if (username != null && refreshToken != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userInfoService.loadUserByUsername(username);

                    if (userDetails.isEnabled()) { // account registered, but email not verified
                        String userRefreshToken = ((UserInfoDetails) userDetails).getRefreshToken();
                        Date userRefreshTokenCreationDate = ((UserInfoDetails) userDetails).getRefreshTokenCreationDate();

                        // if refreshToken is null, fails (when user registers but never logs in, so no refresh token is not created yet)
                        if (userRefreshToken.equals(refreshToken) && isRefreshTokenStillValid(userRefreshTokenCreationDate)) {

                            if (accessTokenIsExpired) { // new access token and refresh token
                                String newRefreshToken = userInfoService.generateNewRefreshToken(username);
                                String newAccessToken = jwtUtil.generateAccessToken(username);

                                response.setHeader("X-Refresh-Token", newRefreshToken);
                                response.setHeader("X-Access-Token", newAccessToken);
                            }

                            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities());
                            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                            SecurityContextHolder.getContext().setAuthentication(authToken);
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("JwtAuthFilter exception: " + e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isRefreshTokenStillValid(Date refreshTokenCreationDate) {
        return refreshTokenCreationDate.getTime() + REFRESH_TOKEN_EXPIRE_DURATION > System.currentTimeMillis();
    }
}

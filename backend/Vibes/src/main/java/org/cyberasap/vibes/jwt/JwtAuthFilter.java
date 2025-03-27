package org.cyberasap.vibes.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.cyberasap.vibes.domain.UserInfo;
import org.cyberasap.vibes.domain.UserInfoDetails;
import org.cyberasap.vibes.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserInfoService userInfoService;
    private final JwtUtil jwtUtil;

    @Autowired
    public JwtAuthFilter(UserInfoService userInfoService, JwtUtil jwtUtil) {
        this.userInfoService = userInfoService;
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        String refreshHeader = request.getHeader("X-Refresh");

        String accessToken = null;
        String refreshToken = null;
        String username = null;


        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
            // TODO: first check if it is expired, if yes, set expired true, and set new expiration date further, to avoid exception
            username = jwtUtil.extractUsername(accessToken);

            if (refreshHeader != null && refreshHeader.startsWith("Token ")) {
                refreshToken = refreshHeader.substring(6);
            }
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userInfoService.loadUserByUsername(username);

            if (jwtUtil.isUsernameValid(accessToken, userDetails)) {
                String userRefreshToken = ((UserInfoDetails)userDetails).getRefreshToken();
                LocalDateTime userRefreshTokenCreationDate = ((UserInfoDetails)userDetails).getRefreshTokenCreationDate();

                if (userRefreshToken == null ||
                        (userRefreshToken.equals(refreshToken) &&
                                userRefreshTokenCreationDate.isAfter(LocalDateTime.now()))) {

                    if (jwtUtil.isTokenExpired(accessToken)) { // new access token and refresh token
                        String newRefreshToken = userInfoService.generateNewRefreshToken(username);
                        String newAccessToken = jwtUtil.generateToken(username);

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

        filterChain.doFilter(request, response);
    }
}

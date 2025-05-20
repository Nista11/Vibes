package org.cyberasap.vibes.config;

import org.cyberasap.vibes.domain.entity.Authority;
import org.cyberasap.vibes.jwt.JwtAuthFilter;
import org.cyberasap.vibes.service.UserInfoService;
import org.cyberasap.vibes.jwt.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    @Primary
    public UserDetailsService userDetailsService() {
        return new UserInfoService();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/user/register",
                                "/api/user/login",
                                "/api/user/verify",
                                "/api/user/new-verification-code",
                                "/api/location/get-all",
                                "/api/event/get-all-by-location/*",
                                "/api/event/get-all").permitAll()
                        .requestMatchers("/api/user/admin/**").hasAuthority(Authority.Role.ADMIN.toString())
                        .requestMatchers("/api/user/**").hasAuthority(Authority.Role.USER.toString())
                        .requestMatchers("/api/location/add").hasAuthority(Authority.Role.EVENT_CREATOR.toString())
                        .requestMatchers("/api/location/get-all-by-user").hasAuthority(Authority.Role.EVENT_CREATOR.toString())
                        .requestMatchers("/api/event/add").hasAuthority(Authority.Role.EVENT_CREATOR.toString())
                        .requestMatchers("/api/event/get-all-by-user-created").hasAuthority(Authority.Role.EVENT_CREATOR.toString())
                        .requestMatchers("/api/event/get-all-by-user-participates").hasAuthority(Authority.Role.USER.toString())
                        .requestMatchers("/api/event/get-by-id-auth/*").hasAuthority(Authority.Role.USER.toString())
                        .requestMatchers("/api/event/participate/*").hasAuthority(Authority.Role.USER.toString())
                        .anyRequest().authenticated())
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService());
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public JwtAuthFilter jwtAuthFilter(UserInfoService userInfoService, JwtUtil jwtUtil) {
        return new JwtAuthFilter(userInfoService, jwtUtil);
    }
}

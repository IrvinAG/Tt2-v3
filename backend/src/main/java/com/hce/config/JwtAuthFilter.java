package com.hce.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);
    private static final int MAX_TOKEN_LENGTH = 2048;

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);

            // Reject excessively long tokens
            if (token.length() > MAX_TOKEN_LENGTH) {
                log.warn("JWT rechazado: token excesivamente largo ({} chars) desde IP: {}",
                        token.length(), request.getRemoteAddr());
                filterChain.doFilter(request, response);
                return;
            }

            if (jwtService.isValid(token)) {
                String username = jwtService.getUsername(token);
                String rol = jwtService.getRol(token);
                Long profesionalId = jwtService.getProfesionalId(token);

                // Validate role format before granting authority
                if (rol != null && rol.matches("^ROLE_(MEDICO|AUDITOR|ADMIN)$")) {
                    var auth = new UsernamePasswordAuthenticationToken(
                            username,
                            profesionalId,
                            List.of(new SimpleGrantedAuthority(rol))
                    );
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    log.warn("JWT con rol inválido: {} para usuario: {}", rol, username);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}

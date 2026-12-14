package com.agrilink.backend.infrastructure;

import com.agrilink.common.enums.UserStatus;
import com.agrilink.domain.port.UserRepositoryPort;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserRepositoryPort userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepositoryPort userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            try {
                UserPrincipal principal = jwtService.parseToken(token);
                var userOpt = userRepository.findById(principal.id());
                if (userOpt.isPresent() && userOpt.get().status() == UserStatus.ACTIVE) {
                    var activeUser = userOpt.get();
                    var activePrincipal = new UserPrincipal(activeUser.id(), activeUser.email(), activeUser.role());
                    var auth = new UsernamePasswordAuthenticationToken(
                            activePrincipal,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + activeUser.role().name()))
                    );
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (JwtException | IllegalArgumentException ex) {
                request.setAttribute("jwtError", ex.getMessage());
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}

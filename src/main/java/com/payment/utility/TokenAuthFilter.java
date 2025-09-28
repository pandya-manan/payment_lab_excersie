package com.payment.utility;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.payment.repository.UserRepository;
import com.payment.entity.User;

import java.io.IOException;
import java.util.Optional;

@Component
public class TokenAuthFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final UserRepository userRepository;

    public TokenAuthFilter(JwtProvider jwtProvider, UserRepository userRepository) {
        this.jwtProvider = jwtProvider;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                var claims = jwtProvider.validate(token).getBody();
                String email = claims.getSubject();
                Integer uidInt = (Integer) claims.get("uid");
                Long uid = uidInt != null ? uidInt.longValue() : ((Number)claims.get("uid")).longValue();
                Optional<User> ou = userRepository.findById(uid);
                if (ou.isPresent()) {
                    User u = ou.get();
                    var auth = new UsernamePasswordAuthenticationToken(u, null, java.util.List.of());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception e) {
                // invalid token -> ignore, no auth set
            }
        }
        chain.doFilter(req, res);
    }
}

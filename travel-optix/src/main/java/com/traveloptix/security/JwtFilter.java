package com.traveloptix.security;

import com.traveloptix.model.User;
import com.traveloptix.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String method = request.getMethod();
        String uri = request.getRequestURI();

        System.out.println("========================================");
        System.out.println("JWT FILTER: " + method + " " + uri);

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null) {
            System.out.println("JWT FILTER: Header found = "
                    + authHeader.substring(0,
                        Math.min(40, authHeader.length())) + "...");
        } else {
            System.out.println("JWT FILTER: NO Authorization header!");
        }

        String token = null;
        String email = null;

        if (authHeader != null
                && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            try {
                email = jwtUtil.extractEmail(token);
                System.out.println("JWT FILTER: Email from token = " + email);
            } catch (Exception e) {
                System.out.println("JWT FILTER: Token extraction FAILED = "
                        + e.getMessage());
            }
        }

        if (email != null && SecurityContextHolder
                .getContext()
                .getAuthentication() == null) {

            Optional<User> userOptional =
                    userRepository.findByEmail(email);

            if (userOptional.isPresent()) {
                User user = userOptional.get();

                System.out.println("JWT FILTER: User found = "
                        + user.getEmail()
                        + " | Role = " + user.getRole());

                boolean valid = jwtUtil.validateToken(
                        token, user.getEmail());

                System.out.println("JWT FILTER: Token valid = " + valid);

                if (valid) {
                    List<SimpleGrantedAuthority> authorities =
                            List.of(new SimpleGrantedAuthority(
                                    "ROLE_" + user.getRole()));

                    System.out.println("JWT FILTER: Authority = ROLE_"
                            + user.getRole());

                    UsernamePasswordAuthenticationToken
                            authToken =
                            new UsernamePasswordAuthenticationToken(
                                    user,
                                    null,
                                    authorities);

                    authToken.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request));

                    SecurityContextHolder.getContext()
                            .setAuthentication(authToken);

                    System.out.println("JWT FILTER: Authentication SET successfully");
                } else {
                    System.out.println("JWT FILTER: Token INVALID - auth NOT set");
                }
            } else {
                System.out.println("JWT FILTER: User NOT found in DB for email = "
                        + email);
            }
        } else {
            if (email == null) {
                System.out.println("JWT FILTER: email is null - skipping auth");
            } else {
                System.out.println("JWT FILTER: Auth already exists - skipping");
            }
        }

        System.out.println("JWT FILTER: Final auth = "
                + SecurityContextHolder.getContext().getAuthentication());
        System.out.println("========================================");

        filterChain.doFilter(request, response);
    }
}
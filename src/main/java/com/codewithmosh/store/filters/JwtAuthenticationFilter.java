package com.codewithmosh.store.filters;

import com.codewithmosh.store.entities.Role;
import com.codewithmosh.store.services.Jwt;
import com.codewithmosh.store.services.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var header = request.getHeader("Authorization");
        if(header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.replace("Bearer ", "");
        Jwt jwt = jwtService.parseToken(token);
        if(jwt == null || jwt.isExpired() || !"access".equals(jwt.getType())){
            filterChain.doFilter(request, response);
            return;
        }
        // 1. Extract details directly from the validated token
        //String email = jwtService.getEmailFromToken(token);
        Long userUd = jwt.getUserId();
        Role role = jwt.getRole();
        // 2. Map string roles to GrantedAuthority
        // 3. Create the authenticated token directly (No AuthenticationManager needed!)
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                String.valueOf(userUd),
                null,           // credentials are not needed for JWT
                List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))   // populated straight from the JWT claims
        );
        authentication.setDetails(new WebAuthenticationDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);

    }
}

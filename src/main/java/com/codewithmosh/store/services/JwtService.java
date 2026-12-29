package com.codewithmosh.store.services;

import com.codewithmosh.store.config.JwtConfig;
import com.codewithmosh.store.entities.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtConfig jwtConfig;

    public Jwt generateAccessToken(User user) {
        return generateToken(user, jwtConfig.getAccessTokenExpiration(), "access");
    }

    public Jwt generateRefreshToken(User user) {
        return generateToken(user, jwtConfig.getRefreshTokenExpiration(), "refresh");
    }

    public Jwt parseToken(String token) {
        try {
            JwtParser parser = getParser();
            SecretKey key = Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes());
            Claims claims = parser.parseSignedClaims(token).getPayload();
            return new Jwt(claims, key);
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    private JwtParser getParser() {
        return Jwts.parser().verifyWith(Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes())).build();
    }


    private Jwt generateToken(User user, long duration, String type){
        SecretKey key = Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes());

        Claims claims = Jwts.claims()
                .subject(String.valueOf(user.getId()))
                .add("email", user.getEmail())
                .add("name", user.getName())
                .add("role", user.getRole())
                .add("type", type)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + duration * 1000))
                .build();

        return new Jwt(claims, key);
    }

}

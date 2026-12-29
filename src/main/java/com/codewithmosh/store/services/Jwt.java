package com.codewithmosh.store.services;

import com.codewithmosh.store.entities.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;

import javax.crypto.SecretKey;
import java.util.Date;

@RequiredArgsConstructor
public class Jwt {
    private final Claims claims;
    private final SecretKey key;

    public boolean isExpired(){
        //expiration time >  now time -> valid
        //expiration time <= now time -> invalid
        //is expired => [!(expiration > now)]
        return !claims.getExpiration().after(new Date());
    }

    public Long getUserId(){
        return Long.valueOf(claims.getSubject());
    }

    public Role getRole(){
        return Role.valueOf(claims.get("role", String.class));
    }

    public String getType(){
        return claims.get("type", String.class);
    }

    public String toString(){
        return Jwts.builder()
                .claims(claims)
                .signWith(key)
                .compact();
    }
}

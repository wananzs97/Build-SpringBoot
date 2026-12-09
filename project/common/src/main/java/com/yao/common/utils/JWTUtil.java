package com.yao.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

public class JWTUtil {

    public static String createToken(String secretKey, Date ttlmillis, Map<String, Object> claims) {
        SecretKey key = getSecretKey(secretKey);
        String token = Jwts.builder().signWith(key, Jwts.SIG.HS256)
                .claims(claims)
                .expiration(ttlmillis)
                .compact();
        return token;
    }

    public static Claims parseToken(String token, String secretKey) {
        SecretKey key = getSecretKey(secretKey);
        return     Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
    }


    private static SecretKey getSecretKey(String secretKey) {
        // 从配置类中获取 Base64 字符串，然后解码并生成 SecretKey
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
    }
}

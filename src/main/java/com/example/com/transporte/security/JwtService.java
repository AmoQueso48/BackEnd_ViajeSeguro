package com.example.com.transporte.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @Value("${app.ec2:false}")
    private boolean ec2;

    private SecretKey signingKey;

    @jakarta.annotation.PostConstruct
    void inicializarClave() {
        if (ec2 && (secretKey.isBlank() || secretKey.getBytes(StandardCharsets.UTF_8).length < 32)) {
            throw new IllegalStateException("EC2 requiere JWT_SECRET de al menos 32 bytes.");
        }
        signingKey = secretKey.isBlank() ? Jwts.SIG.HS256.key().build() : Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    private SecretKey getSigningKey() { return signingKey; }

    public String generarToken(String email, String rol) {
        return Jwts.builder()
                .subject(email)
                .claim("rol", rol)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey())
                .compact();
    }

    public String extraerEmail(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    public String extraerRol(String token) {
        return extraerClaim(token, claims -> claims.get("rol", String.class));
    }

    public <T> T extraerClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimsResolver.apply(claims);
    }

    public boolean esTokenValido(String token, String email) {
        final String emailToken = extraerEmail(token);
        Date expiracion = extraerClaim(token, Claims::getExpiration);
        return (emailToken.equals(email) && !expiracion.before(new Date()));
    }
}
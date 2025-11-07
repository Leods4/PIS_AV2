package com.example.demo.security; // Ou com.example.demo.security

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys; // ✅ correct

/**
 * Classe Utilitária para operações com JWT (gerar, validar, extrair).
 * Referenciada pelo JwtAuthorizationFilter e AuthenticationController.
 */
@Component
public class JwtUtil {

    // Injeta os valores do application.properties
    
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    // Chave secreta para assinar o token
    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // 1. Geração do Token (usado no login)
    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setSubject(username) // Define o "dono" do token (no nosso caso, o email)
                .setIssuedAt(now) // Data de emissão
                .setExpiration(expiryDate) // Data de expiração
                .signWith(getKey(), SignatureAlgorithm.HS256) // Assina com a chave secreta
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token);

            return !isTokenExpired(token);

        } catch (ExpiredJwtException e) {
            System.out.println("❌ Token expirado");
        } catch (MalformedJwtException e) {
            System.out.println("❌ Token malformado");
        } catch (UnsupportedJwtException e) {
            System.out.println("❌ Formato de token não suportado");
        } catch (SecurityException e) {
            System.out.println("❌ Token com assinatura inválida");
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Token vazio ou nulo");
        }

        return false;
    }



    // 3. Funções Helper (para extrair dados do token)

    // Extrai o username (email) do token
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    // Extrai a data de expiração
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    // Verifica se o token expirou
    private boolean isTokenExpired(String token) {
        final Date expirationDate = getExpirationDateFromToken(token);
        return expirationDate.before(new Date());
    }

    // Função genérica para extrair um "claim" (dado) específico do token
    private <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    // Extrai *todos* os dados (claims) do corpo do token
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
package com.example.demo.security; // Novo pacote 'security'

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro que intercepta todas as requisições para validar o token JWT
 * enviado no header Authorization. 
 */
@Component
public class JwtAuthorizationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil; // (Ainda não criado)

    @Autowired
    private UserDetailsService userDetailsService; // (Será o UserDetailsServiceImpl)

    @Override
        protected void doFilterInternal(
                @NonNull HttpServletRequest request,
                @NonNull HttpServletResponse response,
                @NonNull FilterChain filterChain
        ) throws ServletException, IOException {


        // 1. Pega o cabeçalho Authorization
        String header = request.getHeader("Authorization");

        // 2. Verifica se o token existe e está no formato "Bearer "
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7); // Remove o "Bearer "
            
            // 3. Valida o token usando o JwtUtil
            if (jwtUtil.validateToken(token)) {
                
                // 4. Se válido, busca o username (email)
                String username = jwtUtil.getUsernameFromToken(token);
                
                // 5. Carrega o usuário (Aluno ou Coordenador)
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // 6. Autentica o usuário no contexto do Spring Security
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        // 7. Continua a cadeia de filtros
        filterChain.doFilter(request, response);
    }
}
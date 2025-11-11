package com.example.demo.controllers; // Pacote padrão dos controllers

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dtos.LoginDTO;
import com.example.demo.dtos.TokenDTO;
import com.example.demo.security.JwtUtil;

import jakarta.validation.Valid;

/**
 * Controller responsável pelo endpoint de autenticação.
 * Conforme AV2, expõe o POST /auth/login.
 */
@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Endpoint de login.
     * Recebe email e senha, valida no AuthenticationManager,
     * e retorna um token JWT se as credenciais forem válidas.
     */
    @PostMapping("/login")
    public ResponseEntity<TokenDTO> login(@Valid @RequestBody LoginDTO loginDTO) {
        
        // 1. Cria o objeto de autenticação com as credenciais (email/senha)
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
            loginDTO.getEmail(), 
            loginDTO.getSenha()
        );

        // 2. O AuthenticationManager (configurado no SecurityConfig) usa o
        //    UserDetailsServiceImpl para buscar o usuário e o PasswordEncoder
        //    para comparar as senhas.
        //    Se as senhas não baterem, ele lança uma BadCredentialsException
        //    (que o GlobalExceptionHandler pode capturar como 401 Unauthorized)
        Authentication authentication = authenticationManager.authenticate(authToken);

        // 3. Se a autenticação foi bem-sucedida, pega os dados do usuário
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        
        // 4. Gera o token JWT usando o username (email)
        String token = jwtUtil.generateToken(userDetails.getUsername());

        // 5. Retorna o token em um DTO
        return ResponseEntity.ok(new TokenDTO(token));
    }
}
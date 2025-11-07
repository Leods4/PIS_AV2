package com.example.demo.config; // Pacote de configuração

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.demo.security.JwtAuthorizationFilter; 

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService; 

    @Autowired
    private JwtAuthorizationFilter jwtAuthorizationFilter; 

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http, PasswordEncoder passwordEncoder) throws Exception {
        AuthenticationManagerBuilder authBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authBuilder.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
        return authBuilder.build();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            .authorizeHttpRequests(authorize -> authorize
                
                // 3a. Libera os endpoints públicos
                
                // --- MUDANÇA AQUI ---
                // Libera o index, a página de login, e o dashboard
                .requestMatchers(HttpMethod.GET, 
                    "/",              // Permite o /
                    "/index.html",    // Permite o index.html
                    "/login.html",    // Permite a página de login
                    "/dashboard.html" // Permite a página principal
                ).permitAll()
                // --- FIM DA MUDANÇA ---
                
                .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                .requestMatchers("/h2-console/**").permitAll() 
                
                // 3b. Regras de autorização da AV2
                .requestMatchers(HttpMethod.POST, "/inscricao").hasRole("ALUNO")
                .requestMatchers(HttpMethod.POST, "/documento").hasRole("ALUNO")
                
                .requestMatchers(HttpMethod.PUT, "/inscricao/**").hasRole("COORDENADOR")
                .requestMatchers(HttpMethod.PUT, "/documento/**").hasRole("COORDENADOR")
                
                // 3d. Trava todos os outros endpoints
                .anyRequest().authenticated()
            )
            
            .addFilterBefore(jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter.class)
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()));

        return http.build();
    }
}
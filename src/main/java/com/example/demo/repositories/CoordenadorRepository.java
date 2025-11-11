package com.example.demo.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.models.Coordenador; // <-- Adicionado

@Repository
public interface CoordenadorRepository extends JpaRepository<Coordenador, Long> {
    
    // --- MUDANÇA (AV2) ---
    // Necessário para o UserDetailsServiceImpl carregar o usuário pelo email
    // e para o CoordenadorService verificar emails duplicados
    Optional<Coordenador> findByEmail(String email);
}
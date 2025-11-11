package com.example.demo.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.models.Aluno;

@Repository
public interface AlunoRepository extends JpaRepository<Aluno, Long> {
    
    // Método da AV1 (usado no AlunoService)
    Optional<Aluno> findByCpf(String cpf);

    // --- MUDANÇA (AV2) ---
    // Necessário para o UserDetailsServiceImpl carregar o usuário pelo email
    Optional<Aluno> findByEmail(String email);


    //Validação de duplicidade
    boolean existsByCpf(String cpf);
}
package com.example.demo.config; // Ou qualquer pacote, como 'com.example.demo'

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.models.Aluno;
import com.example.demo.repositories.AlunoRepository;

/**
 * Esta classe é executada automaticamente na inicialização do Spring Boot.
 * É usada para popular o banco de dados em memória (H2) com dados de teste.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Verifica se o repositório de alunos está vazio
        if (alunoRepository.count() == 0) {
            
            // Cria um Aluno de Teste
            Aluno alunoTeste = new Aluno();
            alunoTeste.setNome("Aluno de Teste");
            alunoTeste.setEmail("aluno@email.com"); // Email para login
            alunoTeste.setCpf("11122233344"); // CPF (deve ser único)
            
            // Codifica a senha antes de salvar (NUNCA salve em texto puro)
            alunoTeste.setSenha(passwordEncoder.encode("12345678")); 
            
            alunoRepository.save(alunoTeste);
            
            System.out.println(">>> USUÁRIO ALUNO DE TESTE CRIADO: aluno@email.com | senha=12345678");
        }
    }
}
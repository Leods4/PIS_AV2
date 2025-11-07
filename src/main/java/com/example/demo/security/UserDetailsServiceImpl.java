package com.example.demo.security; // Ou o pacote 'security'

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.demo.models.Aluno;
import com.example.demo.models.Coordenador;
import com.example.demo.repositories.AlunoRepository;
import com.example.demo.repositories.CoordenadorRepository;

/**
 * Serviço de autenticação híbrida (conforme AV2).
 * Implementa a interface UserDetailsService do Spring Security.
 * É responsável por carregar usuários (Aluno ou Coordenador)
 * pelo username (que definimos como email).
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private CoordenadorRepository coordenadorRepository;

    /**
     * Método principal do Spring Security para carregar um usuário.
     * @param username (Neste sistema, o 'username' é o email)
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        
        // 1. Procura o usuário como Aluno
        Optional<Aluno> alunoOpt = alunoRepository.findByEmail(username);
        if (alunoOpt.isPresent()) {
            // Encontrou um Aluno. Retorna, pois Aluno implementa UserDetails
            return alunoOpt.get();
        }

        // 2. Se não for Aluno, procura como Coordenador
        Optional<Coordenador> coordenadorOpt = coordenadorRepository.findByEmail(username);
        if (coordenadorOpt.isPresent()) {
            // Encontrou um Coordenador. Retorna, pois Coordenador implementa UserDetails
            return coordenadorOpt.get();
        }

        // 3. Se não encontrou em nenhum dos repositórios, lança a exceção
        throw new UsernameNotFoundException("Usuário (Aluno ou Coordenador) não encontrado com o email: " + username);
    }
}
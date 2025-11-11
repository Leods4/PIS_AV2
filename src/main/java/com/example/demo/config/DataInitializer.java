package com.example.demo.config;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.models.Aluno;
import com.example.demo.models.Atividade;
import com.example.demo.models.Categoria;
import com.example.demo.models.Coordenador;
import com.example.demo.repositories.AlunoRepository;
import com.example.demo.repositories.AtividadeRepository;
import com.example.demo.repositories.CategoriaRepository;
import com.example.demo.repositories.CoordenadorRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private CoordenadorRepository coordenadorRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private AtividadeRepository atividadeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        // ---------------------- ALUNO ----------------------
        if (alunoRepository.count() == 0) {
            Aluno alunoTeste = new Aluno();
            alunoTeste.setNome("Aluno de Teste");
            alunoTeste.setEmail("aluno@email.com");
            alunoTeste.setCpf("11122233344");
            alunoTeste.setSenha(passwordEncoder.encode("12345678"));
            alunoRepository.save(alunoTeste);

            System.out.println(">>> ALUNO DE TESTE CRIADO");
        }

        // ---------------------- COORDENADOR ----------------------
        Coordenador coord;
        if (coordenadorRepository.count() == 0) {
            coord = new Coordenador();
            coord.setNome("Coordenador Geral");
            coord.setEmail("coordenador@email.com");
            coord.setTelefone("11999999999");
            coord.setSenha(passwordEncoder.encode("admin12345"));
            coordenadorRepository.save(coord);

            System.out.println(">>> COORDENADOR CRIADO");
        } else {
            coord = coordenadorRepository.findAll().get(0);
        }

        // ---------------------- CATEGORIA ----------------------
        Categoria categoria;
        if (categoriaRepository.count() == 0) {
            categoria = new Categoria();
            categoria.setNome("Extensão");
            categoria.setDescricao("Atividades relacionadas à extensão universitária.");
            categoria.setCargaMaxima(40);
            categoriaRepository.save(categoria);

            System.out.println(">>> CATEGORIA CRIADA");
        } else {
            categoria = categoriaRepository.findAll().get(0);
        }

        // ---------------------- ATIVIDADE ----------------------
        if (atividadeRepository.count() == 0) {
            Atividade atividade = new Atividade();
            atividade.setCategoria(categoria);
            atividade.setCoordenador(coord);
            atividade.setNome("Projeto Comunitário");
            atividade.setDescricao("Projeto voluntário de impacto social.");
            atividade.setCargaHoraria(20);
            atividade.setDataInicio(LocalDate.now());
            atividade.setDataFim(LocalDate.now().plusMonths(2));

            atividadeRepository.save(atividade);

            System.out.println(">>> ATIVIDADE CRIADA: Projeto Comunitário (20h)");
        }
    }
}

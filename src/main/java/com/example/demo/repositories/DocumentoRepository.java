package com.example.demo.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.models.Documento;

@Repository
public interface DocumentoRepository extends JpaRepository<Documento, Long> {

    List<Documento> findByAluno_Id(Long alunoId);

    List<Documento> findByAtividade_Id(Long atividadeId);

    List<Documento> findByCoordenador_Id(Long coordenadorId);
}
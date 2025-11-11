package com.example.demo.models;

import java.time.LocalDate;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = Inscricao.TABLE_NAME, uniqueConstraints = {
    @UniqueConstraint(columnNames = {"aluno_id", "atividade_id"}, name = "uk_aluno_atividade")
})
public class Inscricao {
    public static final String TABLE_NAME = "inscricao";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "aluno_id", nullable = false, updatable = false)
    @NotNull
    private Aluno aluno;

    @ManyToOne
    @JoinColumn(name = "atividade_id", nullable = false, updatable = false)
    @NotNull
    private Atividade atividade;

    @Column(name = "data_inscricao", nullable = false)
    @NotNull
    private LocalDate dataInscricao;

    @Column(name = "status", length = 20, nullable = false)
    @NotNull
    @NotEmpty
    @Size(max = 20)
    private String status;

    public Inscricao() {
        this.status = "PENDENTE"; // Status padrão definido pela AV1
    }

    public Inscricao(Long id, Aluno aluno, Atividade atividade, LocalDate dataInscricao, String status) {
        this.id = id;
        this.aluno = aluno;
        this.atividade = atividade;
        this.dataInscricao = dataInscricao;
        this.status = status;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }
    public Atividade getAtividade() { return atividade; }
    public void setAtividade(Atividade atividade) { this.atividade = atividade; }
    public LocalDate getDataInscricao() { return dataInscricao; }
    public void setDataInscricao(LocalDate dataInscricao) { this.dataInscricao = dataInscricao; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    
    // --- MUDANÇA: Métodos set...Id removidos ---
    /*
     * @JsonProperty("alunoId")
     * public void setAlunoId(Long alunoId) { ... }
     *
     * @JsonProperty("atividadeId")
     * public void setAtividadeId(Long atividadeId) { ... }
     */
     // Esta lógica será movida para DTOs e Services, conforme AV2


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Inscricao other = (Inscricao) obj;
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
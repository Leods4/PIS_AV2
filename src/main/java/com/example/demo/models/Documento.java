package com.example.demo.models;

import java.time.LocalDate;
import java.util.Objects;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = Documento.TABLE_NAME)
public class Documento {

    public static final String TABLE_NAME = "documento";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true)
    private Long id;

    @Column(name = "nome_arquivo", length = 255, nullable = false)
    @NotNull
    @NotEmpty
    @Size(min = 3, max = 255)
    private String nomeArquivo;

    @Column(name = "caminho", length = 255, nullable = false)
    @NotNull
    @NotEmpty
    private String caminho;

    @Column(name = "data_envio", nullable = false)
    @NotNull
    private LocalDate dataEnvio;

    @Column(name = "status", length = 20, nullable = false)
    private String status = "PENDENTE"; // Status padrão definido pela AV1 [cite: 5]

    @Column(name = "observacao", columnDefinition = "TEXT")
    private String observacao;

    @ManyToOne
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    @ManyToOne
    @JoinColumn(name = "atividade_id", nullable = false)
    private Atividade atividade;

    @ManyToOne
    @JoinColumn(name = "coordenador_id")
    @OnDelete(action = OnDeleteAction.SET_NULL) // Anotação mantida
    private Coordenador coordenador;

    public Documento() {}

    public Documento(Long id, String nomeArquivo, String caminho, LocalDate dataEnvio, String status, String observacao) {
        this.id = id;
        this.nomeArquivo = nomeArquivo;
        this.caminho = caminho;
        this.dataEnvio = dataEnvio;
        this.status = status;
        this.observacao = observacao;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNomeArquivo() { return nomeArquivo; }
    public void setNomeArquivo(String nomeArquivo) { this.nomeArquivo = nomeArquivo; }
    public String getCaminho() { return caminho; }
    public void setCaminho(String caminho) { this.caminho = caminho; }
    public LocalDate getDataEnvio() { return dataEnvio; }
    public void setDataEnvio(LocalDate dataEnvio) { this.dataEnvio = dataEnvio; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }
    public Atividade getAtividade() { return atividade; }
    public void setAtividade(Atividade atividade) { this.atividade = atividade; }
    public Coordenador getCoordenador() { return coordenador; }
    public void setCoordenador(Coordenador coordenador) { this.coordenador = coordenador; }

    
    // --- MUDANÇA: Métodos set...Id removidos ---
    /*
     * @JsonProperty("alunoId")
     * public void setAlunoId(Long alunoId) { ... }
     *
     * @JsonProperty("atividadeId")
     * public void setAtividadeId(Long atividadeId) { ... }
     *
     * @JsonProperty("coordenadorId")
     * public void setCoordenadorId(Long coordenadorId) { ... }
     */
     // Esta lógica será movida para DTOs e Services, conforme AV2 


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Documento other = (Documento) obj;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
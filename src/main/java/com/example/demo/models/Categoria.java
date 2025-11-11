package com.example.demo.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = Categoria.TABLE_NAME)
public class Categoria {

    public static final String TABLE_NAME = "categoria";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true)
    private Long id;

    @Column(name = "nome", length = 100, nullable = false)
    @NotNull
    @NotEmpty
    @Size(min = 2, max = 100)
    private String nome;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "carga_maxima", nullable = false)
    @NotNull // Garante que o valor não seja nulo
    private Integer cargaMaxima;

    // 🔗 Relacionamento: uma categoria tem várias atividades
    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore // Evita a serialização da lista de atividades para o cliente
    private List<Atividade> atividades = new ArrayList<>();

    public Categoria() {}

    public Categoria(Long id, String nome, String descricao, Integer cargaMaxima) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.cargaMaxima = cargaMaxima;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Integer getCargaMaxima() { return cargaMaxima; }
    public void setCargaMaxima(Integer cargaMaxima) { this.cargaMaxima = cargaMaxima; }

    public List<Atividade> getAtividades() { return atividades; }
    public void setAtividades(List<Atividade> atividades) { this.atividades = atividades; }

    // equals e hashCode consistentes com outras entidades
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Categoria other = (Categoria) obj;
        // Compara com base no ID, se não for nulo
        if (this.id == null) {
            if (other.id != null) return false;
        } else if (!this.id.equals(other.id)) {
            return false;
        }
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        // Usa uma constante para objetos com ID nulo
        final int prime = 31;
        return prime + Objects.hashCode(this.id);
    }
}
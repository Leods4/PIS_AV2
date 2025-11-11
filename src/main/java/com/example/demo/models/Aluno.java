package com.example.demo.models;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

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
@Table(name = Aluno.TABLE_NAME)
public class Aluno implements UserDetails { // <-- MUDANÇA 1: Implementa UserDetails

    public static final String TABLE_NAME = "aluno";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true)
    private Long id;

    @Column(name = "nome", length = 100, nullable = false)
    @NotNull
    @NotEmpty
    @Size(min = 2, max = 100)
    private String nome;

    @Column(name = "cpf", length = 11, nullable = false, unique = true)
    @NotNull
    @NotEmpty
    @Size(min = 11, max = 11)
    private String cpf;

    @Column(name = "email", length = 100, nullable = false, unique = true) // <-- Adicionado unique = true
    @NotNull
    @NotEmpty
    @Size(min = 5, max = 100)
    private String email;

    // --- MUDANÇA 2: Adição do campo de senha ---
    @Column(name = "senha", length = 60, nullable = false) // length = 60 para hash BCrypt
    @NotNull
    @NotEmpty
    @Size(min = 8, max = 60) // O min=8 é validado no DTO, mas o max=60 é do BCrypt
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // Só permite escrita (desserialização)
    private String senha;

    // Relacionamento: um aluno pode ter várias inscrições
    @OneToMany(mappedBy = "aluno", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Inscricao> inscricoes = new ArrayList<>();

    // Relacionamento: um aluno pode enviar vários documentos
    @OneToMany(mappedBy = "aluno", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Documento> documentos = new ArrayList<>();

    public Aluno() {
    }

    // Construtor atualizado
    public Aluno(Long id, String nome, String cpf, String email, String senha) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.senha = senha;
    }

    // Getters e Setters
    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return this.nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return this.cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Getter/Setter para senha
    // O getter é necessário para o Spring Security (método getPassword())
    public String getSenha() {
        return this.senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public List<Inscricao> getInscricoes() {
        return inscricoes;
    }

    public void setInscricoes(List<Inscricao> inscricoes) {
        this.inscricoes = inscricoes;
    }

    public List<Documento> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<Documento> documentos) {
        this.documentos = documentos;
    }

    // equals e hashCode (atualizado para incluir senha no hash)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Aluno other = (Aluno) obj;
        return Objects.equals(id, other.id) &&
                Objects.equals(cpf, other.cpf) &&
                Objects.equals(email, other.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, cpf, email);
    }


    // --- MUDANÇA 3: Implementação dos métodos UserDetails ---

    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Define o papel (Role) deste usuário. 
        return List.of(new SimpleGrantedAuthority("ROLE_ALUNO"));
    }

    @Override
    public String getPassword() {
        // Retorna a senha para o Spring Security 
        return this.senha;
    }

    @Override
    public String getUsername() {
        // Define qual campo será usado como "username" para login.
        // O documento  sugere email ou CPF. Email é mais comum.
        return this.email;
    }

    // Métodos padrão do UserDetails.
    // Para esta aplicação, podemos assumir que as contas estão sempre ativas.
    
    @Override
    @JsonIgnore
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isEnabled() {
        return true;
    }
}
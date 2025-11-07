package com.example.demo.models;

import java.util.ArrayList;
import java.util.Collection; // <-- Importação adicionada
import java.util.List;
import java.util.Objects;

import org.springframework.security.core.GrantedAuthority; // <-- Importação adicionada
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore; // <-- Importação adicionada
import com.fasterxml.jackson.annotation.JsonProperty; // <-- Importação adicionada
import com.fasterxml.jackson.annotation.JsonProperty.Access; // <-- Importação adicionada

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = Coordenador.TABLE_NAME)
public class Coordenador implements UserDetails { // <-- MUDANÇA 1: Implementa UserDetails
    public static final String TABLE_NAME = "coordenador";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true)
    private Long id;

    @Column(name = "nome", length = 100, nullable = false)
    @NotNull
    @NotEmpty
    @Size(min = 1, max = 100)
    private String nome;

    @Column(name = "email", length = 100, nullable = false, unique = true)
    @NotNull
    @NotEmpty
    @Email
    @Size(max = 100)
    private String email;

    @Column(name = "telefone", length = 20)
    @Size(max = 20)
    private String telefone;

    // --- MUDANÇA 2: Adição do campo de senha ---
    @Column(name = "senha", length = 60, nullable = false) // length = 60 para hash BCrypt
    @NotNull
    @NotEmpty
    @Size(min = 8, max = 60)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // Só permite escrita
    private String senha;


    @OneToMany(mappedBy = "coordenador", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonProperty(access = Access.WRITE_ONLY)
    private List<Atividade> atividades = new ArrayList<Atividade>();

    public Coordenador() {}

    // Construtor atualizado
    public Coordenador(Long id, String nome, String email, String telefone, String senha) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.senha = senha;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    // Getter/Setter para senha
    public String getSenha() {
        return this.senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public List<Atividade> getAtividades() {
        return atividades;
    }

    public void setAtividades(List<Atividade> atividades) {
        this.atividades = atividades;
    }

    // equals e hashCode (mantendo a lógica original de comparar apenas por ID)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Coordenador other = (Coordenador) obj;
        return Objects.equals(id, other.id); // Lógica original simplificada
    }

    @Override
    public int hashCode() {
        return Objects.hash(id); // Lógica original simplificada
    }


    // --- MUDANÇA 3: Implementação dos métodos UserDetails ---

    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Define o papel (Role) deste usuário. 
        return List.of(new SimpleGrantedAuthority("ROLE_COORDENADOR"));
    }

    @Override
    public String getPassword() {
        // Retorna a senha para o Spring Security
        return this.senha;
    }

    @Override
    public String getUsername() {
        // Define qual campo será usado como "username" para login. 
        return this.email;
    }

    // Métodos padrão do UserDetails.
    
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
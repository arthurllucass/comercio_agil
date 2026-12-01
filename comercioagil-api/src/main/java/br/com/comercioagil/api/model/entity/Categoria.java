package br.com.comercioagil.api.model.entity;

import br.com.comercioagil.api.model.enums.CategoryType;
import br.com.comercioagil.api.model.enums.Status;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "categoria", uniqueConstraints = {
        @UniqueConstraint(name = "uk_categoria_nome_tipo", columnNames = { "nome", "tipo" })
})
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoryType tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    public Categoria() {

    }

    public Categoria(String nome, String descricao, CategoryType tipo) {
        this.nome = nome;
        this.descricao = descricao;
        this.tipo = tipo;
        this.status = Status.ATIVO;

    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public CategoryType getTipo() {
        return tipo;
    }

    public void setTipo(CategoryType tipo) {
        this.tipo = tipo;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

}

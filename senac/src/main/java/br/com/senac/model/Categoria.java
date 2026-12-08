package br.com.senac.model;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "categoria")
public class Categoria {

    @OneToMany (mappedBy = "categoria")
    private List<Produto> produtos = new ArrayList<>();

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(
        name = "slug",
        nullable = false,
        unique = true,
        updatable = false,
        length = 140
    )
    private String slug;

    public Categoria() {

    }


    public Categoria(String nome) {
        this.nome = nome;
    }

    public Categoria(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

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

    public String getName() {
        return getNome();
    }

    public void setName(String nome) {
        setNome(nome);
    }

    public String getSlug() {
        return slug;
    }

    public List<Produto> getProdutos() {
        return produtos;
    }

    @Override
    public String toString() {
        return nome;
    }

    @PrePersist
    public void prePersist() {
        if (slug == null || slug.isBlank()) {
            slug = gerarSlug(nome);
        }
    }
    
    

    private String gerarSlug(String texto) {
        if (texto == null || texto.isBlank()) {
            return UUID.randomUUID().toString().substring(0, 8);
        }

        String base = Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("(^-|-$)", "");

        return base.isEmpty()
            ? UUID.randomUUID().toString().substring(0, 8)
            : base + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    public void adicionarProduto(Produto produto) {
        produtos.add(produto);
        produto.setCategoria(this);
    }

}

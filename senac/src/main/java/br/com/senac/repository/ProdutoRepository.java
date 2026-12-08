package br.com.senac.repository;

import java.util.List;

import br.com.senac.model.Produto;
import jakarta.persistence.EntityManager;
public class ProdutoRepository extends GenericRepository<Produto, Integer> {

    public ProdutoRepository() {
        super(Produto.class);
    }

    public List<Produto> buscarPorNome(String termo) {
        try (EntityManager em = getEntityManagerFactory().createEntityManager()) {
            return em.createQuery("""
                SELECT p FROM Produto p
                WHERE lower(p.nome) LIKE lower(:termo)
                ORDER BY p.nome
                """, Produto.class)
                .setParameter("termo", "%" + termo + "%")
                .getResultList();
        }
    }

    public List<Produto> buscarvalor(double min, double max) {
        try (EntityManager em = getEntityManagerFactory().createEntityManager()) {
            return em.createQuery("""
                SELECT p FROM Produto p
                WHERE p.preco BETWEEN :min AND :max
                ORDER BY p.preco
                """, Produto.class)
                .setParameter("min", min)
                .setParameter("max", max)
                .getResultList();
        }
    }

    public List<Produto> buscarPorCategoria(Long categoriaId) {
        try (EntityManager em = getEntityManagerFactory().createEntityManager()) {
            return em.createQuery("""
                SELECT p FROM Produto p
                WHERE p.categoria.id = :categoriaId
                ORDER BY p.nome
                """, Produto.class)
                .setParameter("categoriaId", categoriaId)
                .getResultList();
        }
    }

    public List<Produto> listarPaginado(int pagina, int tamanhoPagina) {
        if (pagina < 0) {
            throw new IllegalArgumentException("A página deve ser maior ou igual a zero");
        }
        if (tamanhoPagina <= 0) {
            throw new IllegalArgumentException("O tamanho da página deve ser maior que zero");
        }

        try (EntityManager em = getEntityManagerFactory().createEntityManager()) {
            return em.createQuery("""
                SELECT p FROM Produto p
                ORDER BY p.nome
                """, Produto.class)
                .setFirstResult(pagina * tamanhoPagina)
                .setMaxResults(tamanhoPagina)
                .getResultList();
        }
    }

    public Double calcularPrecoMedio() {
        try (EntityManager em = getEntityManagerFactory().createEntityManager()) {
            Double media = em.createQuery(
                "SELECT AVG(p.preco) FROM Produto p", Double.class
            ).getSingleResult();
            return media == null ? 0.0 : media;
        }
    }
}

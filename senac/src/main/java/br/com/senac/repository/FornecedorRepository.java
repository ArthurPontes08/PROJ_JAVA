package br.com.senac.repository;

import java.util.List;

import br.com.senac.model.Fornecedor;
import jakarta.persistence.EntityManager;

public class FornecedorRepository extends GenericRepository<Fornecedor, Integer> {
    public FornecedorRepository() {
        super(Fornecedor.class);
    }

    public List<Fornecedor> buscarPorProduto(Integer produtoId) {
        try (EntityManager em = getEntityManagerFactory().createEntityManager()) {
            return em.createQuery("""
                SELECT f FROM Fornecedor f
                JOIN f.produtos p
                WHERE p.id = :produtoId
                ORDER BY f.nome
                """, Fornecedor.class)
                .setParameter("produtoId", produtoId)
                .getResultList();
        }
    }
}
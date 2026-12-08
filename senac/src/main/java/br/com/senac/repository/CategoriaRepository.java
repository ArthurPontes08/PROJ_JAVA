package br.com.senac.repository;

import java.util.List;

import br.com.senac.model.Categoria;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class CategoriaRepository {

    private final EntityManagerFactory emf;

    public CategoriaRepository() {
        emf = Persistence.createEntityManagerFactory("uc13");
    }

    public void salvar(Categoria categoria) {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(categoria);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;
        } finally {
            em.close();
        }
    }

    public Categoria buscarPorId(Integer id) {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            Categoria categoria = em.find(Categoria.class, id);
            em.getTransaction().commit();
            return categoria;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;
        } finally {
            em.close();
        }
    }

    public List<Categoria> listarTodas() {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            List<Categoria> categorias = em.createQuery("""
                SELECT c FROM Categoria c
                ORDER BY c.nome
                """, Categoria.class)
                .getResultList();

            em.getTransaction().commit();
            return categorias;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;
        } finally {
            em.close();
        }
    }

    public boolean existePorNome(String nome) {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            Long total = em.createQuery("""
                SELECT COUNT(c) FROM Categoria c
                WHERE LOWER(c.nome) = LOWER(:nome)
                """, Long.class)
                .setParameter("nome", nome)
                .getSingleResult();
            em.getTransaction().commit();
            return total > 0;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void fechar() {
        if (emf.isOpen()) {
            emf.close();
        }
    }
}

package br.com.senac.repository;

import br.com.senac.model.Produto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;

public class ProdutoRepository {

    private final EntityManagerFactory emf;

    public ProdutoRepository() {
        this.emf = Persistence.createEntityManagerFactory("uc13");
    }

    public void salvar(Produto produto) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(produto);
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

 
    public Produto buscarPorId(long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Produto.class, id);
        } finally {
            em.close();
        }
    }

   
    public void atualizar(Produto produto) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(produto);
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

   
    public void deletar(long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Produto produto = em.find(Produto.class, id);

            if (produto != null) {
                em.remove(produto);
                em.getTransaction().commit();
                System.out.println("Produto ID " + id + " deletado com sucesso!");
            } else {
                em.getTransaction().rollback();
                System.out.println("Erro: Produto ID " + id + " não encontrado.");
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Produto> buscarPorNome(String termo) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            List<Produto> produtos = em.createQuery("""
                    SELECT p FROM Produto p 
                    WHERE LOWER(p.nome) LIKE LOWER(:termo)
                    ORDER BY p.nome
                    """, Produto.class)
                    .setParameter("termo", "%" + termo + "%")
                    .getResultList();

            em.getTransaction().commit();
            return produtos;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Produto> buscarPorFaixaDePreco(double min, double max) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            List<Produto> produtos = em.createQuery("""
                    SELECT p FROM Produto p 
                    WHERE p.preco BETWEEN :min AND :max
                    ORDER BY p.preco ASC
                    """, Produto.class)
                    .setParameter("min", min)
                    .setParameter("max", max)
                    .getResultList();

            em.getTransaction().commit();
            return produtos;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Produto> listarTodos() {
        EntityManager em = emf.createEntityManager();

        try {

            em.getTransaction().begin();

            List<Produto> produtos = em.createQuery("""
                    SELECT p FROM Produto p
                    ORDER BY p.nome 
                    """, Produto.class)
                    .getResultList();

            em.getTransaction().commit();

            return produtos;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }

    }

    public Long contarQuantidadeEstoq() {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Long total = em.createQuery("""
                    SELECT COUNT(p) FROM Produto p
                    """, Long.class)
                    .getSingleResult();

            em.getTransaction().commit();
            return total;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Double calcularPrecoMedia() {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            Double media = em.createQuery("""
                SELECT AVG(p.preco) FROM Produto p
                    """, Double.class)
                    .getSingleResult();

            em.getTransaction().commit();
            return media;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Double CalcularSomaEstoq() {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            
            Double total = em.createNamedQuery("""
                SELECT SUM(p.preco) FROM Produto p
                    """,Double.class)
                    .getSingleResult();
                    return total;

    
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
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }


    public List<Produto> BuscarProdutosPagina(int pagina, int quantidadePorPagina) {
        EntityManager em = emf.createEntityManager();

        try {

            em.getTransaction().begin();

            int posicaoInicial = (pagina - 1) * quantidadePorPagina;

            List<Produto> produtos = em.createQuery("""
                    SELECT p FROM Produto p
                    ORDER BY p.nome
                    """, Produto.class)
                    .setFirstResult(posicaoInicial)
                    .setMaxResults(quantidadePorPagina)
                    .getResultList();

            em.getTransaction().commit();

            return produtos;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }

    }

    
}